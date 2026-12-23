# Priestess

A Minecraft Forge mod (MC 1.20.1 / Forge 47.4.10) adding **Terra** — a standalone
Overworld-like dimension with 15 custom biomes across a hand-authored map of Terra, and
jigsaw structures.

| | |
|---|---|
| Mod ID | `priestess` |
| Dimension | `priestess:terra` |
| Base package | `com.jyhrie.priestess` |
| Getting in | `/execute in priestess:terra run tp @s ~ ~ ~` — there is no portal yet |

---

## The one thing to understand first

**Almost nothing in this mod is registered at runtime.** The dimension, biomes,
noise settings and structures are *datapack JSON* that gets generated from the Java
in `world/dimension/` by a build task:

```
edit Java in world/dimension/  ──►  ./gradlew runData  ──►  src/generated/resources/**.json  ──►  loaded by the game
```

So the workflow for any worldgen change is:

1. Edit the Java.
2. Run `./gradlew runData`.
3. *Then* run `./gradlew runClient`.

If you skip step 2, the game loads the **old** JSON and your change silently does nothing.

Two rules that follow from this:

- **Never hand-edit anything under `src/generated/resources/`.** `runData` overwrites it.
- **Worldgen changes need a fresh world.** Already-generated chunks keep their old
  terrain and biomes forever. Delete the test world in `run/saves/` and make a new one.

What *is* registered in code at runtime, all wired up in `Priestess.java`: items, blocks,
block entities, the creative tab, mob effects, entity types, the two worldgen codecs, the
structure placement type, the Oripathy capability and the `DungeonSync` network channel.

---

## Project layout

```
src/main/java/com/jyhrie/priestess/
├── Priestess.java                  main mod class, MOD_ID, runtime registration
├── PriestessConfig.java            serverconfig/priestess-server.toml — lockdown + flight
├── config/                         ← config/priestess/*.toml — every combat number
│   ├── Stats.java                  shared: the Block/Weapon types, bounds, applying to entities
│   ├── BossStats.java              boss.toml — the three bosses
│   ├── MinibossStats.java          miniboss.toml — the miniboss tier
│   ├── MobStats.java               mob.toml — the twelve trash mobs
│   └── WeaponStats.java            weapon.toml — damage, swing speed, ability fractions
├── block/
│   ├── ModBlocks.java              block registry (auto-registers BlockItems too)
│   ├── DungeonSealed.java          marks a block as gated; carries the immunities
│   ├── SealedBlock.java            base: a cube you cannot mine until its dungeon is done
│   ├── SealedPillarBlock.java      the same, for anything with an axis
│   ├── BossSummonerBlock.java      base: hold the catalyst, right-click, boss stands up
│   ├── JesseltonProjectorBlock.java  its Mansfield instance
│   ├── DorothysTerminalBlock.java    its Dorothy's Vision instance
│   └── entity/
│       ├── ModBlockEntities.java   one type, shared by every summoner
│       └── BossSummonerBlockEntity.java  the spent countdown and whose boss it is
├── item/
│   ├── ModItems.java               item registry
│   ├── ModCreativeTabs.java        the "Priestess" creative tab
│   ├── ModTags.java                item tag keys — the Curios slot tag lives here
│   └── TemplateModuleItem.java     the reference Curios module; wears, does nothing
├── damage/ModDamageTypes.java      damage types (datapack JSON, like worldgen)
├── effect/
│   ├── ModEffects.java             Open Wounds + Acute Oripathy, and both level tables
│   └── InertMobEffect.java         an effect that does nothing; oripathy code reads it
├── entity/                         ← the Columbia roster
│   │                                 root = registry + base classes only
│   ├── ModEntities.java            entity types, attributes, spawn placements
│   ├── EntityStats.java            writes config/'s numbers onto mobs as they join a level
│   ├── BossMonster.java            base: boss bar + "the world cannot take it away"
│   ├── GeoMonster.java             base: melee goals + GeckoLib plumbing, nothing else
│   ├── mobs/                       ← the trash mobs, one package per dungeon
│   │   ├── OriginiumSlug.java      belongs to no dungeon; no mechanics left on it
│   │   ├── dorothysvision/
│   │   │   ├── DvFailure.java      melee, drops Medium — the swarm
│   │   │   ├── DvReplica.java      melee, drops Medium — the baseline
│   │   │   └── DvBionic.java       melee, drops Medium — the wall
│   │   ├── mansfieldbreak/
│   │   │   ├── MbImprisonedPugilist.java    melee — a zombie by another name
│   │   │   ├── MbImprisonedRecidivist.java  melee — bigger, heavier, unkiteable
│   │   │   └── MbImprisonedSniper.java      ranged — real arrows, strafes like a skeleton
│   │   └── undertides/
│   │       ├── SvRunner.java       melee — faster than a sprinting player
│   │       ├── SvSpitter.java      ranged — hitscan spit on a vanilla ranged goal
│   │       ├── SvReaper.java       melee — hardest non-boss hit, and slow
│   │       ├── SvCrawler.java      melee — knee-high, comes in numbers
│   │       └── SvPiercer.java      melee — glass cannon
│   ├── minibosses/                 ← boss bar, but a fight *inside* a dungeon
│   │   └── SvTheFirstToTalk.java   melee, enrages at half health
│   ├── bosses/
│   │   ├── MbJesseltonWilliams.java  Mansfield boss — two phases, drops the Master Key
│   │   ├── DvAwaken.java           Dorothy's boss — GeckoLib model, drops Dreamland
│   │   └── SvBishopQuintus.java    Sal Viento boss — fully immobile, hitscan beam
│   └── projectiles/
│       └── ArtsBeam.java           the shared hitscan attack (a helper, not an entity)
├── client/                         ← client only; models and renderers
│   ├── PriestessClient.java        renderer + layer bindings
│   ├── PriestessModelLayers.java   geometry for the slug, the one hand-built mesh
│   ├── PriestessEntityModel.java   the shared placeholder model
│   ├── PriestessMobRenderer.java   one renderer for the two non-GeckoLib mobs
│   ├── PriestessGeoRenderer.java   its opposite number for the shared GeckoLib mobs
│   └── DvAwakenRenderer.java       GeckoLib renderer for "Awaken", which cannot share
├── oripathy/                       ← the infection
│   ├── Oripathy.java               the value, its thresholds, the capability
│   ├── OripathyProvider.java       attaches it to a Player, saves it to NBT
│   ├── OripathyEvents.java         symptoms, carrying it through death
│   └── OripathyCommand.java        /oripathy get|set|add
├── progression/                    ← the gates: what a dungeon locks until you finish it
│   ├── Dungeon.java                the dungeons, and all three facts about each
│   ├── DungeonProgress.java        who has cleared what (shared or per player)
│   ├── DungeonLockdown.java        you cannot mine a dungeon you have not cleared
│   ├── DungeonSync.java            tells the client, so the refusal isn't a rubber-band
│   ├── FlightRestriction.java      whole biomes refuse flight until their dungeon is done
│   └── DungeonCommand.java         /dungeon list|clear|seal
├── datagen/                        ← turns the Java below into JSON
│   ├── DataGenerators.java         wires up every provider
│   ├── ModBlockStateProvider.java  blockstates + block models
│   ├── ModBlockTagsProvider.java   sealed_by/*, wither_immune, mineable/* — a mechanic
│   ├── ModItemTagsProvider.java    curios:module — what makes a module wearable
│   ├── ModCuriosDataProvider.java  the Module slot itself, and granting it to players
│   ├── ModDamageTypeTagsProvider.java  which vanilla damage tags ours join
│   ├── ModItemModelProvider.java   item models
│   ├── ModLanguageProvider.java    en_us.json
│   ├── ModLootTableProvider.java   block drops
│   ├── ModTerraPreviewProvider.java  renders docs/terra_world_preview.png
│   └── ModWorldGenProvider.java    registry bootstrap order for all worldgen
├── world/dimension/
│   ├── ModDimensions.java          dimension type + chunk generator wiring
│   ├── ModBiomes.java              biome definitions (colors, temperature, mobs)
│   ├── ModNoiseSettings.java       terrain shape + surface blocks
│   ├── ModStructures.java          structure declarations
│   ├── ModStructurePlacements.java the one placement type this mod adds
│   ├── SingleInRegionStructurePlacement.java  one per world, anywhere in a region
│   └── AnchorReport.java           logs where those landed, on operator login
└── world/terra/                    ← the map: where everything actually is
    ├── TerraRegion.java            every region, its map colour, its 8 biomes
    ├── TerraSlot.java              the 8 terrain classes and their elevations
    ├── TerraMap.java               loads the PNGs, warps and samples them
    ├── TerraMapBiomeSource.java    the BiomeSource that reads the map
    ├── TerraElevationFunction.java exposes map elevation to the terrain splines
    ├── TerraReliefFunction.java    exposes map relief to the terrain splines
    ├── TerraMapPreview.java        renders docs/terra_world_preview.png
    └── TerraAnchors.java           picks a spot in a region for a one-per-world structure

src/main/resources/                 ← hand-authored assets (safe to edit)
├── assets/priestess/textures/block/*.png
├── data/priestess/structures/*.nbt
└── data/priestess/terra/
    ├── regions.png                 ← THE MAP. one flat colour per region
    ├── elevation.png               ← greyscale height, 0 = abyss, 255 = peak
    └── relief.png                  ← greyscale ruggedness, 0 = flat, 255 = crag

tools/generate_terra_map.py         regenerates regions + elevation from a layout
tools/generate_relief_map.py        first draft of relief.png, from regions.png
tools/generate_placeholder_art.py   placeholder mob, item, plant and slot-icon textures
tools/fetch_material_art.py         downloads the Material icons from arknights.wiki.gg
tools/generate_placeholder_models.py  placeholder .geo.json, with UVs packed automatically
tools/generate_placeholder_dungeons.py  the three dungeon .nbt files
docs/WORLDGEN.md                    the map, terrain, biomes and surface rules
docs/COMMANDS.md                    every command, mod and vanilla, and test recipes
docs/DUNGEON_BLOCKS.md              adding a block gated behind a dungeon, and adding a dungeon
docs/FLOWERS_LITTER.md              adding a flower or ground litter: cutout models, petal states
docs/SCORE_MOVEMENTS.md             the storyline, chapter by chapter
docs/BOSSES.md                      per-boss design and fight notes
docs/STATS.md                       the balance config: every mob, boss, weapon and ability number
docs/BOSS_SPAWNERS.md               the summoning altars: GeckoLib block models and rendering
docs/SPAWNING.md                    why nothing spawns naturally, and how to change that
docs/CURIOS.md                      the Module slot, and adding a wearable module
docs/WEAPONS.md                     building a weapon: click hooks, abilities, projectiles
docs/TOOLTIPS.md                    flavour text, hold-Shift detail blocks, animated names
docs/RARITIES.md                    adding a rarity tier above vanilla's four
docs/LETHALITY WEAPONS.md           weapons ported in from Lethality, and what changed on the way
docs/terra_world_preview.png        what the generator will actually produce (datagen writes it)

src/generated/resources/            ← GENERATED, do not edit
```

---

## Adding an item

1. **Register it** in `item/ModItems.java`:

   ```java
   public static final RegistryObject<Item> JOKLUM_CRYSTAL = ITEMS.register("joklum_crystal",
           () -> new Item(new Item.Properties()));
   ```

   (You'll need `import net.minecraftforge.registries.RegistryObject;` back.)

2. **Add the texture** at `src/main/resources/assets/priestess/textures/item/joklum_crystal.png`
   (16×16).

3. **Give it a model** in `datagen/ModItemModelProvider.java`:

   ```java
   basicItem(ModItems.JOKLUM_CRYSTAL.get());
   ```

4. **Name it** in `datagen/ModLanguageProvider.java`:

   ```java
   add(ModItems.JOKLUM_CRYSTAL.get(), "Joklum Crystal");
   ```

5. `./gradlew runData`

It appears in the Priestess creative tab automatically — the tab iterates
`ModItems.ITEMS`, so there is no list to keep in sync.

### Adding a material

The Arknights upgrade and trading materials are not written out one by one. `item/Material.java`
holds one enum constant per material — display name and rarity — and everything else iterates
it: `ModItems.register` creates the items, `ModItemModelProvider` and `ModLanguageProvider` walk
`Material.values()`, and the creative tab picks them up with the rest of `ModItems.ITEMS`.

So a new material is **one line in the enum**, then:

```bash
python tools/fetch_material_art.py   # pulls its icon from the wiki
./gradlew runData
```

The fetcher reads the enum too, looks each display name up as `File:<name>.png`, and trims and
centres the result on a transparent 64×64 canvas — the wiki's icons are not square, and
Minecraft reads a non-square item sprite as an animation strip and refuses to load it. If the
wiki file is named something other than the display name, add it to `TITLE_OVERRIDES`. A
material the wiki does not have at all gets reported by name instead; draw it a glyph in
`tools/generate_placeholder_art.py` like `OROBERYL` and `ORIGEOMETRY`.

Registry id is the constant name lowercased, so `RMA70_12` is `priestess:rma70_12`.

---

## Adding a block

Blocks are a little more work than items because a block needs a blockstate, a model,
a loot table, and a matching item.

1. **Register it** in `block/ModBlocks.java` using the `registerBlock` helper — it
   registers the `BlockItem` for you:

   ```java
   public static final RegistryObject<Block> KAZDEL_BASALT = registerBlock("kazdel_basalt",
           () -> new Block(BlockBehaviour.Properties.copy(Blocks.BASALT)));
   ```

   `BlockBehaviour.Properties.copy(...)` inherits hardness, tool, sound and blast
   resistance from a vanilla block. Pick a vanilla block that behaves the way you want.

   Use a specific block class when you want vanilla behaviour — e.g. `IBERIAN_SAND` is a
   `SandBlock` so it falls under gravity:

   ```java
   () -> new SandBlock(0xE6C280, BlockBehaviour.Properties.copy(Blocks.SAND))
   //                  ^ dust colour shown when it falls
   ```

2. **Add the texture** at `src/main/resources/assets/priestess/textures/block/kazdel_basalt.png`.

3. **Blockstate + model** in `datagen/ModBlockStateProvider.java`:

   ```java
   simpleBlockWithItem(ModBlocks.KAZDEL_BASALT.get(), cubeAll(ModBlocks.KAZDEL_BASALT.get()));
   ```

   `cubeAll` uses the same texture on all six faces and expects it at the path in step 2.

4. **Loot table** in `datagen/ModLootTableProvider.java` → `BlockLoot.generate()`:

   ```java
   this.dropSelf(ModBlocks.KAZDEL_BASALT.get());
   ```

   **This is not optional.** `getKnownBlocks()` reports every registered block, and
   datagen *fails* if a known block has no loot table. If you get a datagen error
   naming your new block, this is the step you missed.

5. **Name it** in `datagen/ModLanguageProvider.java`:

   ```java
   add(ModBlocks.KAZDEL_BASALT.get(), "Kazdel Basalt");
   ```

6. `./gradlew runData`

To then make terrain actually *use* the block, see
[Surface rules](docs/WORLDGEN.md#surface-rules).

A **plant** is not one of these. A flower or a patch of fallen petals needs a cutout render
type, a flat item sprite and — for litter — a loot table that reads the block's state, none of
which `simpleBlockWithItem` and `dropSelf` will give you:
**[docs/FLOWERS_LITTER.md](docs/FLOWERS_LITTER.md)**.

---

## Worldgen

**Terra's geography is a hand-authored map, not climate noise.** Three PNGs in
`src/main/resources/data/priestess/terra/` decide everything: `regions.png` (one flat
colour per region), `elevation.png` (greyscale height) and `relief.png` (greyscale
ruggedness). A custom `BiomeSource` reads the region, elevation picks one of eight terrain
slots, and the pair picks the biome. The same elevation drives the terrain height splines,
which is what keeps beaches at sea level instead of halfway up a mountain.

**Elevation and relief are separate on purpose.** Elevation says how high the ground is;
relief says how much it rises and falls once it gets there. Grey in `relief.png` reads
directly as blocks — 0 is dead flat, 80 is ordinary rolling country at ±15 blocks, 255 is
a broken crag at ±48 — and that is the height of a spur, not its spacing. Relief used to
be derived from elevation, which meant brightening a mountain quietly made it bumpier as
well as taller, and a high plateau or a rugged lowland could not be authored at all.
Relief is damped to zero at the waterline whatever you paint, so coastlines stay clean.

![Terra](docs/terra_world_preview.png)

*What the generator will actually produce. `runData` rewrites this every time, so it is never
out of date with the PNGs. `tools/generate_terra_map.py` also emits a shaded political map at
`docs/terra_map_preview.png` — that one is not committed, so run the tool if you want it.*

### Scale, origin and height

| | Value | Defined in |
|---|---|---|
| **World width** | 65,536 blocks | `TerraMap.WORLD_WIDTH_BLOCKS` — **the scale knob** |
| **Map resolution** | 4092 × 4092 px | Java reads it from the PNG |
| **Blocks per pixel** | 16 | derived: world width ÷ image width |
| **World size** | 65,536 × 65,536 blocks | derived: height follows the image aspect |
| **X / Z range** | −32,768 → +32,768, both axes | derived |
| **Origin (0, 0)** | **in Columbia** — this is spawn, and where the chapter starts | `ORIGIN_AT_BLOCK_X/Z` |
| **Origin shift** | −10,240, −3,072 | `ORIGIN_AT_BLOCK_X/Z`, `TerraMap.java` — paste a region's coordinates in to spawn there |
| **Mountain spur spacing** | ~128 blocks | `rangeScale`, derived from world width — **not** from blocks/px |
| **Lowest ground** | y 28 | first knot of `mapHeight` |
| **Highest ground** | y 244 base, **y 292 with relief** | last knot of `mapHeight` + `ruggedness` × `reliefVariation` |
| **Sea level** | y 124 | `sea_level` in `ModNoiseSettings.java` |
| **World floor / ceiling** | y −64 / y 320 | `NoiseSettings.create(-64, 384, …)` |
| **Off the N / S edge** | Infy Icefield / Foehn Hotlands, forever | the map's own top and bottom rows |
| **Off the E / W edge** | open ocean, forever | the map's own left and right columns |
| **Seed-dependent?** | No. Terra is the same in every world. | — |

Grey value in `elevation.png` becomes a world height like this:

```
grey 0-255 ──/255──► elevation 0..1 ──×2−1──► density −1..1 ──mapHeight──► terrainHeight
                                                                                │
                                                     surfaceY = 128 + 128 × terrainHeight
```

So a `mapHeight` knot reads `y = 128 + 128 × value`, and only ~28 blocks of headroom are
left above the tallest peaks. Details and the full "if you want to change X" table are in
[docs/WORLDGEN.md](docs/WORLDGEN.md#scale-origin-and-height).

**→ Full reference: [docs/WORLDGEN.md](docs/WORLDGEN.md)** — how the PNGs are read, the
terrain slot table with the grey values to paint, adding regions and biomes, surface
rules, terrain splines, and troubleshooting.

Quick pointers:

| I want to change… | Edit |
|---|---|
| Where a region physically sits | `data/priestess/terra/regions.png` |
| How high the ground is | `data/priestess/terra/elevation.png` |
| Which biome a region wears at a given height | `world/terra/TerraRegion.java` |
| Sky/fog/water colour, temperature, rain, mob spawns | `world/dimension/ModBiomes.java` |
| Which blocks the ground is made of | `ModNoiseSettings.createSurfaceRules()` |
| How bumpy a place is | `data/priestess/terra/relief.png` — paint it |
| How far apart mountain spurs are | `rangeScale` in `ModNoiseSettings` |
| The whole map layout, from scratch | `tools/generate_terra_map.py` |

> **If terrain comes out as gravel after repainting the map**, check `rangeScale`. Spur
> size is derived from `WORLD_WIDTH_BLOCKS`, *not* from blocks-per-pixel — repainting at a
> finer resolution must not shrink the mountains. It used to key off blocks-per-pixel,
> which turned a 4092px repaint into ridges 16 blocks apart carrying ±28 blocks of relief.

After any worldgen change: `./gradlew runData`, then check
`docs/terra_world_preview.png` and the datagen log — the log prints every region's share
of the world, a teleport coordinate for each, and shouts about any region that came out
unreachable. **Worldgen changes need a fresh world**; delete the test world in
`run/saves/`.

---

## Adding a structure

Structures are declared **once** in the CONFIGURATION BLOCK of `ModStructures.java`. The
three bootstrap methods derive the template pool, the structure and the structure set
from that single declaration, so you never touch them.

1. **Build it in-game** with structure blocks, save it, then copy the `.nbt` from
   `run/saves/<world>/generated/minecraft/structures/` to
   `src/main/resources/data/priestess/structures/my_structure.nbt`.

2. **Declare it** in the static block:

   ```java
   registerStructure(
           "kazdel_spire",                     // structure id -> priestess:kazdel_spire
           List.of("kazdel_spire_a",           // .nbt file names, chosen at random,
                   "kazdel_spire_b"),          //   equal weight
           ModBiomes.KAZDEL_CRAGS,             // biome it spawns in
           24,                                 // spacing: avg chunks between attempts
           8,                                  // separation: min chunks apart (< spacing!)
           78341265,                           // salt: any int, UNIQUE per structure
           UniformHeight.of(VerticalAnchor.absolute(-12), VerticalAnchor.absolute(-4)),
           true                                // project onto the heightmap
   );
   ```

3. `./gradlew runData`

Notes on the fields:

- **`spacing` / `separation`** control density. `separation` **must** be less than
  `spacing` or the game throws on load. Lower spacing = more common. The existing ice
  spike uses `spacing = 1, separation = 0`, which is "attempt in every chunk" — very
  dense, good for scatter decoration, bad for landmarks.
- **`salt`** must be unique across structures. Two structures sharing a salt will try to
  generate at exactly the same chunk coordinates.
- **`heightProvider`** is the vertical offset applied *relative to* the heightmap when
  `projectToHeightmap` is true. The ice spike's `-12 … -4` sinks it into the ground so
  its base isn't left floating.
- **NBT naming**: the entry `"kazdel_spire_a"` resolves to
  `data/priestess/structures/kazdel_spire_a.nbt`. A typo here produces a missing-template
  error at worldgen time, not at datagen time.
- The structure targets exactly one biome. For several biomes, change
  `HolderSet.direct(biomes.getOrThrow(data.targetBiome()))` in `bootstrapStructures` to
  take a list.

### One per world

A landmark that gates progression cannot use `registerScattered` — a spacing is "one per
*area*", never "one, ever", and two Mansfield State Prisons means two Master Keys. Use
`registerUnique` instead, which names a **region** rather than a spacing:

```java
registerUnique(
        "mansfield_state_prison",
        List.of("mansfield_state_prison"),
        ModBiomes.COLUMBIA,          // biome it must land in — checked when the chunk generates
        TerraRegion.COLUMBIA,        // region the spot is drawn from
        UniformHeight.of(VerticalAnchor.absolute(-2), VerticalAnchor.absolute(-1)),
        true
);
```

There is no coordinate here and none in the generated JSON either. The JSON names the
region; `TerraAnchors` scans the map for land well inside it and picks a spot **from the
world seed** when the world is created. So it is one per world, anywhere in that biome, and
somewhere different in every save.

Two notes:

- **The coordinates are only in the server log.** `/locate` searches about a hundred chunks
  and these can be thousands away. `TerraAnchors` logs its picks at world creation —
  `Terra anchors in COLUMBIA for seed …` — and that is the only place they exist.
- **Declaration order picks who goes where.** Several unique structures in one region are
  dealt positions in the order declared, at least 1024 blocks apart. Re-ordering the
  configuration block reshuffles them within an existing seed.

---

## Content and storyline

The mod's content is organised into **score movements** — one per chapter, each a region of
Terra, the dungeons in it, the things living in them, and the item that unlocks the next.

| Movement | Code | Region | Ends with |
|---|---|---|---|
| I — Columbia: Those who Take the Future | `dv_`, `mb_` | Columbia | Blueprint: Originium Refinement |
| II — Ægir: Glimpse of the Depths | `sv_` | Ægir / the Iberian coast | *not decided* |

**Everything in them is scaffolding.** The mobs are placeholder cube models, the dungeons are
Python-generated rather than built, and **nothing in the mod spawns naturally** — every mob is
reached through its spawn egg or placed by a structure.

**→ Full storyline, rosters and per-mob design:
[docs/SCORE_MOVEMENTS.md](docs/SCORE_MOVEMENTS.md)**

Test with the spawn eggs — every mob has one, in the Priestess tab:

```
/give @s priestess:mb_jesselton_williams_spawn_egg
/give @s priestess:sv_bishop_quintus_spawn_egg
/locate structure priestess:mansfield_state_prison    only if you are already near it
```


### The dungeon code

Every mob belonging to a dungeon is prefixed with that dungeon's code, in whichever case the
thing being named calls for:

| | Dorothy's Vision | Mansfield Break | Under Tides | belongs to none |
|---|---|---|---|---|
| Registry id, assets | `dv_failure` | `mb_imprisoned_sniper` | `sv_runner` | `originium_slug` |
| Spawn egg | `dv_failure_spawn_egg` | `mb_imprisoned_sniper_spawn_egg` | `sv_runner_spawn_egg` | `originium_slug_spawn_egg` |
| Constant | `DV_FAILURE` | `MB_IMPRISONED_SNIPER` | `SV_RUNNER` | `ORIGINIUM_SLUG` |
| Class / file | `DvFailure.java` | `MbImprisonedSniper.java` | `SvRunner.java` | `OriginiumSlug.java` |
| **Display name** | **Failure** | **Imprisoned Sniper** | **Runner** | **Originium Slug** |

Dorothy's Vision is Failure, Replica, Bionic and "Awaken"; Mansfield Break is the three
Imprisoned and Jesselton Williams; Under Tides is the five trash mobs, The First to Talk and
Bishop Quintus. The Originium Slug has no code because it belongs to no dungeon. Renderers
follow the boss they draw — `DvAwakenRenderer`.

**The code is not always the package's initials.** It was for the first two — `dv_` ↔
`dorothysvision/`, `mb_` ↔ `mansfieldbreak/` — but Under Tides is coded `sv_`, for **Sal
Viento**, the town it happens in. The code is a stable two-letter handle chosen once; the
folder is named for the dungeon. When they disagree, this table is the authority.

Bishop Quintus's id is likewise `sv_bishop_quintus`, not `sv_sal_viento_bishop_quintus` — the
code already carries "Sal Viento", and only the display name spells it out.

**The display names are the one place the prefix never appears.** A player sees "Failure" and
"Jesselton Williams"; they never see `dv_` or `Mb`. Each mob's class javadoc also still opens
with its in-game name, so when editing these files rename identifiers freely and leave the
prose alone.

---

## Progression

Two mechanics, both keyed off one flag per dungeon: **have you cleared it**. Everything lives
in `progression/`, and both are configurable in `serverconfig/priestess-server.toml`. (Combat
numbers are four separate, installation-wide configs under `config/priestess/`, see
`docs/STATS.md`.)

Every dungeon is one constant in `Dungeon.java`, which is the only place its three facts meet
— the structure that is its physical extent, what clears it, and which biomes it ungrounds.
Adding a dungeon is adding a constant; the lockdown and the flight ban both iterate the enum,
and `DungeonProgress` keys its records off `getSerializedName()`. A dungeon is cleared by
killing a declared boss, or by **picking up** a declared item for one that ends in a chest
rather than a fight. One with neither declared can never seal anything — `isCleared` fails
open on it deliberately, because a seal with no key is unrecoverable.

**Where the flag lives** is a config choice. `lockdown.sharedProgress=false` (the default)
gives every player their own record, on the Forge-persisted player tag so it survives death;
`true` gives one world-wide `SavedData`. Both storages always exist and only one is read, so
flipping the config back restores exactly what was there — nothing migrates, because
"everyone cleared it" and "this player cleared it" are not the same fact.

### The lockdown

**One rule: a block in `priestess:sealed_by/<dungeon>` cannot be mined by a player who has not
cleared that dungeon**, wherever in the world it stands. A block joins that tag by extending
`SealedBlock` and naming its dungeon — `ModBlockTagsProvider` derives the tag from the block
class, so the constructor argument is the only place the gate is declared. The tag name comes
from the enum constant, so a dungeon cannot point at another's blocks.

Two sets are gated today: the five Rhine Lab Arts Lab blocks behind `dorothys_vision`, and the
two Sal Viento Catacombs blocks behind `under_tides`.

**→ How to add one: [docs/DUNGEON_BLOCKS.md](docs/DUNGEON_BLOCKS.md)**

**A dungeon seals no area.** Gating the structure was tried and removed: it covers a *region*,
so it catches the generator's backfill and every pipe, door and fitting inside the build along
with the walls that are actually meant to be the gate. Tagging the build set gates exactly the
blocks that are the wall, leaves the furniture mineable, follows those blocks wherever a later
build puts them, and is a datapack file — so growing a gate is JSON rather than code.

Placing is untouched, and the rule does not ask who put a block there — so a gated block you
place is one you cannot take back until you clear that dungeon.

**Three events do the refusing**, all on both sides. `LeftClickBlock` cancels the dig before it
starts and carries the message; `BreakSpeed` pinned to zero holds a dig already in flight;
`BreakEvent` is the authority and backstop. Both sides matter because mining is
client-predicted — a server-only refusal shows the block cracking, shattering and reappearing.
`DungeonSync` sends each player their cleared set, and since block tags already ship with the
datapack the client can answer the whole rule. That is the other reason to gate blocks rather
than an area: structure positions never reach the client at all.

Those five blocks are also blast-proof, piston-proof and wither-proof — `explosionResistance`
and `PushReaction.BLOCK` in `ModBlocks.artsLab()`, plus the `wither_immune` tag. Unlike the
mining gate those never lift, because an explosion, a piston and a wither skull all arrive
without a player whose progress could be consulted.

### The flight ban

Whole biomes refuse flight until the dungeon gating them is cleared. It works by clearing the
vanilla `mayfly`/`flying` ability flags every tick, which catches most modded flight too since
granting the vanilla ability is the usual implementation, and cancels elytra gliding
separately because that is not a flag. **A jetpack that adds to `deltaMovement` directly is not
stopped**; see the class note in `FlightRestriction.java` for why that is not fixable in
general.

**→ `/dungeon list|clear|seal` and test recipes: [docs/COMMANDS.md](docs/COMMANDS.md#dungeon)**

---

## Oripathy

A per-player infection level, in the spirit of Thaumcraft's warp: a single number that
sits on the player, saves with them, and is **never shown**. There is no HUD and no chat
message — you find out how infected you are by noticing that you have started to limp.

| | |
|---|---|
| Range | **1 – 10000**. Everyone carries a trace; there is no zero. |
| Stored as | a capability on the Player → saves to the player file, survives logout |
| Read/written by | `Oripathy.of(player)`, `Oripathy.set(player, n)`, `Oripathy.add(player, n)`, `Oripathy.infect(player, n)` |
| Clamped | always. `add(-99999)` lands on 1, `set(50000)` lands on 10000. |

### Stages

Symptoms are **cumulative** — each stage keeps what the one below it gave you.

| From | Symptoms |
|---|---|
| 1 | none |
| **5000** | Slowness II |
| **7500** | Slowness II + Weakness II |
| **9000** | Slowness II + Weakness II + Blindness |
| **10000** | **Death** — `priestess:oripathy` damage, "*was crystallised by Oripathy*" |

Creative and spectator players are exempt from all of it.

Effects are *refreshed*, not held: `OripathyEvents` tops them up once a second with a
10-second duration. So they never lapse, they fade within 10 s of a cure, and a stronger
or longer potion the player drank is never overwritten or cut short.

### Death and respawn

Oripathy survives death and dimension changes — `PlayerEvent.Clone` copies it onto the new
player. The one exception is dying *of* it: a player killed at 10000 respawns at
**7000** (`Oripathy.AFTER_DEATH`), limping but able to see and fight. Without that they
would respawn still terminal and die again a second later.

### Raising it — two doors, and the difference matters

| Call | For | Open Wounds applies? |
|---|---|---|
| `Oripathy.infect(player, n)` | a **wound** — a mob, a hit, a block that got into you | **yes** |
| `Oripathy.add(player, n)` | ambient exposure, treatment (negative `n`), the command, the acute drain | no |

Content that infects people should call **`infect`**. `add` is the raw number.
`infect` ignores non-positive amounts — a wound that heals you is not a thing, and a
negative one would be made *worse* by Open Wounds, which is backwards.

The only thing raising oripathy by itself today is ambient exposure: **+1 every 15 seconds
while you are in `priestess:terra`**, and nothing else — no regard for biome, depth, or what
you are wearing. That is a placeholder for the real passive model. It goes in through `add`,
so Open Wounds deliberately does not touch it.

### Effects

Two potion effects, registered in `effect/ModEffects.java` — where both level tables live, so
all the tuning for both is in one file. Neither effect does anything on its own; each is a
number that oripathy code reads. Obtainable only via `/effect give` so far.

**Open Wounds** — every wound drives in a flat bonus more. It does not scale the wound, it
adds to it, and it does not touch anything that came through `add`.

| Level | Bonus per wound |
|---|---|
| I | +15 |
| II | +30 |
| III | +50 |

**Acute Oripathy** — a flare-up. The moment it lands it drives a whole dose in, then hands
**90%** of that dose back over the effect's own duration. The remaining 10% is permanent.

| Level | Dose on landing | Drains back | Keeps forever |
|---|---|---|---|
| I | +250 | 225 | 25 |
| II | +500 | 450 | 50 |
| III | +1000 | 900 | 100 |

So `/effect give @s priestess:acute_oripathy 5 2` is +1000 now and −900 spread over those
5 seconds, ending +100 up. The drain is timed to the effect's duration, so a longer `/effect`
means a slower fall, and the icon disappearing and the number settling happen together.

Notes on the two of them together:

- The dose is a **wound**, so Open Wounds adds its bonus on top — but only the dose is
  refunded. Open Wounds III + Acute Oripathy III is +1050 now and **+150 forever**: it makes
  the residue bigger, not the peak.
- Only a **new** flare-up doses you. Re-applying at the same level, or a weaker one under a
  stronger one, just refreshes the timer. Without that, anything reapplying the effect each
  tick would pour in twenty doses a second.
- The drain is *scheduled state*, not a property of the effect: it is stored on the capability
  and saved to NBT, so drinking milk or logging out mid-flare-up still gets you the refund.
  Milk clears the icon, it does not make the dose permanent.
- **Death writes off whatever the flare-up still owed.** You died of the disease; the refund
  is meaningless next to that.
- Levels above III are treated as III rather than extrapolated.

### Command

Op-only (permission level 2) — it is an admin and testing tool, not something a survival
player is meant to consult.

```
/oripathy get [target]            defaults to yourself; also prints the stage name
/oripathy set <targets> <value>   1..10000
/oripathy add <targets> <amount>  negative to treat; result is clamped
```

`get` also reports how much a flare-up still has to drain off, when there is one — otherwise
Acute Oripathy is completely invisible and there is no way to tell it is working.

---

## Testing

```bash
./gradlew runData      # regenerate JSON  — after ANY worldgen change
./gradlew runClient    # launch the game
```

Useful in-game commands (creative + cheats) — **full reference:
[docs/COMMANDS.md](docs/COMMANDS.md)**, including `/dungeon` and per-mechanic test recipes:

```
/execute in priestess:terra run tp @s ~ ~ ~     enter the dimension
/execute in minecraft:overworld run tp @s ~ ~ ~ leave it
/locate biome priestess:infy_icefield           find a biome
/place structure priestess:infy_ice_spike       force-place a structure here
```

Oripathy is invisible, so watch it with `/oripathy get` before and after. Note that creative
and spectator are exempt from ambient gain and from symptoms — **switch to survival** or you
will conclude nothing works:

```
/gamemode survival
/oripathy set @s 1
/effect give @s priestess:open_wounds 60 2      Open Wounds III for a minute
/effect give @s priestess:acute_oripathy 5 2    +1000, then -900 over those 5 s
/oripathy get                                   spam it and watch the number fall
```

If a change doesn't show up, check in this order:

1. Did you run `runData`? Look at the file under `src/generated/resources/` and confirm
   your change is in the JSON.
2. Are you in a **new** world? Old chunks never regenerate.
3. For structures, is the `.nbt` filename exactly right?

## Build

```bash
./gradlew build        # -> build/libs/priestess-1.0.0.jar
```

Mod metadata (id, name, version, description) lives in `gradle.properties`;
`mods.toml` reads it via `${...}` substitution, so edit `gradle.properties`, not
`mods.toml`.
