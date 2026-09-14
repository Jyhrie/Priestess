package com.jyhrie.priestess.config;

import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;

/**
 * Raises vanilla's ceiling on {@code MAX_HEALTH} from 1024 to {@value #MAX_HEALTH}.
 *
 * <p>The ceiling is not advisory: {@code AttributeInstance.calculateValue} ends by passing the
 * total through {@code Attribute.sanitizeValue}, so a value above it is not a bigger number but
 * a clamped one, with nothing logged. 1024 half-hearts is 512 hearts, which a three-boss
 * progression outgrows.
 *
 * <p>{@code maxValue} is private and final in vanilla; {@code META-INF/accesstransformer.cfg}
 * opens it, which is what makes this an assignment rather than a mixin. Both sides need it —
 * the client sanitises the attribute value it is sent, so a client without this transform would
 * draw a boss bar off the clamped 1024 while the server counted to the real number.
 *
 * <p>Raising the ceiling changes nothing by itself. Every creature keeps the health it had, and
 * only a config value above 1024 can reach the new headroom.
 */
public final class AttributeCeiling {

    public static final double MAX_HEALTH = 10240.0;

    /**
     * Call before any {@code AttributeSupplier} is built — those are assembled during mod
     * loading and sanitise as they go, so the mod constructor is the last safe moment.
     */
    public static void raise() {
        ((RangedAttribute) Attributes.MAX_HEALTH).maxValue = MAX_HEALTH;
    }

    private AttributeCeiling() {
    }
}
