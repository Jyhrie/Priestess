#!/usr/bin/env python3
"""Fetch the material item icons from arknights.wiki.gg.

    python tools/fetch_material_art.py

The wiki names every material's file after its display name, so the list is read straight
out of item/Material.java rather than duplicated here — the two cannot drift, and adding a
material to the enum is the only edit needed.

Icons arrive at whatever aspect the wiki holds them at, which is often not square. A
non-square item sprite is read by Minecraft as an animation strip and fails to load, so each
one is trimmed to its opaque bounds and centred on a transparent 64x64 canvas.

Unlike generate_placeholder_art.py this is NOT idempotent in the byte-identical sense — it
re-downloads. It skips files that already exist unless --force is passed.

The icons are Hypergryph's, used here the way the wiki uses them.
"""

import argparse
import io
import os
import re
import sys
import time
import urllib.parse
import urllib.request

from PIL import Image

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
MATERIAL_JAVA = os.path.join(ROOT, "src", "main", "java", "com", "jyhrie",
                             "priestess", "item", "Material.java")
ITEM_TEXTURES = os.path.join(ROOT, "src", "main", "resources", "assets", "priestess",
                             "textures", "item")

API = "https://arknights.wiki.gg/api.php"
USER_AGENT = "TerraFoundation-modding/1.0 (personal Minecraft fan mod)"
SIZE = 64

# Where the wiki's file name is not simply the display name.
TITLE_OVERRIDES = {}


def materials():
    """[(registry id, display name)] in declaration order, read from the enum."""
    with open(MATERIAL_JAVA, encoding="utf-8") as handle:
        source = handle.read()
    pattern = re.compile(r'^\s{4}([A-Z][A-Z0-9_]*)\("([^"]+)",\s*Rarity\.', re.MULTILINE)
    found = [(name.lower(), display) for name, display in pattern.findall(source)]
    if not found:
        sys.exit("no enum constants matched in %s" % MATERIAL_JAVA)
    return found


def get(url):
    request = urllib.request.Request(url, headers={"User-Agent": USER_AGENT})
    with urllib.request.urlopen(request, timeout=30) as response:
        return response.read()


def thumb_urls(titles):
    """{file title: thumbnail url} for a batch of at most 50 File: titles."""
    query = urllib.parse.urlencode({
        "action": "query",
        "titles": "|".join(titles),
        "prop": "imageinfo",
        "iiprop": "url",
        "iiurlwidth": SIZE * 2,  # room to trim before the downscale
        "format": "json",
    })
    import json
    pages = json.loads(get("%s?%s" % (API, query)))["query"]["pages"]
    urls = {}
    for page in pages.values():
        info = page.get("imageinfo")
        if info:
            urls[page["title"]] = info[0].get("thumburl") or info[0]["url"]
    return urls


def square(raw):
    """Trim to the opaque bounds, fit inside SIZE, centre on a transparent canvas."""
    image = Image.open(io.BytesIO(raw)).convert("RGBA")
    bounds = image.split()[3].getbbox()
    if bounds:
        image = image.crop(bounds)
    image.thumbnail((SIZE, SIZE), Image.LANCZOS)
    canvas = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    canvas.paste(image, ((SIZE - image.width) // 2, (SIZE - image.height) // 2))
    return canvas


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--force", action="store_true",
                        help="re-download icons that are already on disk")
    args = parser.parse_args()

    wanted = materials()
    print("%d materials in Material.java" % len(wanted))
    os.makedirs(ITEM_TEXTURES, exist_ok=True)

    pending = []
    for item_id, display in wanted:
        target = os.path.join(ITEM_TEXTURES, "%s.png" % item_id)
        if os.path.exists(target) and not args.force:
            continue
        pending.append((item_id, display, target))

    if not pending:
        print("nothing to do (pass --force to re-download)")
        return

    titles = {}
    for item_id, display, target in pending:
        titles["File:%s.png" % TITLE_OVERRIDES.get(display, display)] = (item_id, target)

    resolved = {}
    batch = list(titles)
    for start in range(0, len(batch), 50):
        resolved.update(thumb_urls(batch[start:start + 50]))
        time.sleep(0.5)

    missing = []
    for title, (item_id, target) in titles.items():
        url = resolved.get(title)
        if not url:
            missing.append((item_id, title))
            continue
        square(get(url)).save(target)
        print("  %s.png  <- %s" % (item_id, title))
        time.sleep(0.25)

    if missing:
        print("\n%d had no file on the wiki:" % len(missing))
        for item_id, title in missing:
            print("  %-32s %s" % (item_id, title))
        print("add the real name to TITLE_OVERRIDES and re-run")


if __name__ == "__main__":
    main()
