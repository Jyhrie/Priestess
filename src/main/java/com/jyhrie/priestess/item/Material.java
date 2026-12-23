package com.jyhrie.priestess.item;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.registries.RegistryObject;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;

/**
 * Arknights' upgrade and trading materials, as plain stackable items. Nothing drops, crafts or
 * consumes them yet — they exist so the recipes that will can be written against real items.
 *
 * <p>Declaration order is creative-tab order, so the tiers below are the shelves a player sees.
 * Rarity is the only mechanical fact, and it stands in for the tier until something reads one.
 */
public enum Material {

    // Tier 1
    DAMAGED_DEVICE("Damaged Device", Rarity.COMMON),
    DIKETON("Diketon", Rarity.COMMON),
    ESTER("Ester", Rarity.COMMON),
    ORIROCK("Orirock", Rarity.COMMON),
    ORIRON_SHARD("Oriron Shard", Rarity.COMMON),
    SUGAR_SUBSTITUTE("Sugar Substitute", Rarity.COMMON),

    // Tier 2
    DEVICE("Device", Rarity.COMMON),
    ORIROCK_CUBE("Orirock Cube", Rarity.COMMON),
    ORIRON("Oriron", Rarity.COMMON),
    POLYESTER("Polyester", Rarity.COMMON),
    POLYKETON("Polyketon", Rarity.COMMON),
    SUGAR("Sugar", Rarity.COMMON),

    // Tier 3
    AGGREGATE_CYCLICENE("Aggregate Cyclicene", Rarity.UNCOMMON),
    AKETON("Aketon", Rarity.UNCOMMON),
    COAGULATING_GEL("Coagulating Gel", Rarity.UNCOMMON),
    COAGULATIVE_NODULE("Coagulative Nodule", Rarity.UNCOMMON),
    COMPOUND_CUTTING_FLUID("Compound Cutting Fluid", Rarity.UNCOMMON),
    CRYSTALLINE_COMPONENT("Crystalline Component", Rarity.UNCOMMON),
    FUSCOUS_FIBER("Fuscous Fiber", Rarity.UNCOMMON),
    GRINDSTONE("Grindstone", Rarity.UNCOMMON),
    INCANDESCENT_ALLOY("Incandescent Alloy", Rarity.UNCOMMON),
    INTEGRATED_DEVICE("Integrated Device", Rarity.UNCOMMON),
    LOXIC_KOHL("Loxic Kohl", Rarity.UNCOMMON),
    MANGANESE_ORE("Manganese Ore", Rarity.UNCOMMON),
    ORIROCK_CLUSTER("Orirock Cluster", Rarity.UNCOMMON),
    ORIRON_CLUSTER("Oriron Cluster", Rarity.UNCOMMON),
    POLYESTER_PACK("Polyester Pack", Rarity.UNCOMMON),
    RMA70_12("RMA70-12", Rarity.UNCOMMON),
    SEMI_SYNTHETIC_SOLVENT("Semi-Synthetic Solvent", Rarity.UNCOMMON),
    SUGAR_PACK("Sugar Pack", Rarity.UNCOMMON),
    TRANSMUTED_SALT("Transmuted Salt", Rarity.UNCOMMON),

    // Tier 4
    CHIRAL_REFRACTOR("Chiral Refractor", Rarity.RARE),
    CRYSTALLINE_CIRCUIT("Crystalline Circuit", Rarity.RARE),
    CUTTING_FLUID_SOLUTION("Cutting Fluid Solution", Rarity.RARE),
    CYCLICENE_PREFAB("Cyclicene Prefab", Rarity.RARE),
    GRINDSTONE_PENTAHYDRATE("Grindstone Pentahydrate", Rarity.RARE),
    INCANDESCENT_ALLOY_BLOCK("Incandescent Alloy Block", Rarity.RARE),
    KETON_COLLOID("Keton Colloid", Rarity.RARE),
    MANGANESE_TRIHYDRATE("Manganese Trihydrate", Rarity.RARE),
    OPTIMIZED_DEVICE("Optimized Device", Rarity.RARE),
    ORIROCK_CONCENTRATION("Orirock Concentration", Rarity.RARE),
    ORIRON_BLOCK("Oriron Block", Rarity.RARE),
    POLYESTER_LUMP("Polyester Lump", Rarity.RARE),
    POLYMERIZED_GEL("Polymerized Gel", Rarity.RARE),
    REFINED_SOLVENT("Refined Solvent", Rarity.RARE),
    RMA70_24("RMA70-24", Rarity.RARE),
    SOLIDIFIED_FIBER_BOARD("Solidified Fiber Board", Rarity.RARE),
    SUGAR_LUMP("Sugar Lump", Rarity.RARE),
    TRANSMUTED_SALT_AGGLOMERATE("Transmuted Salt Agglomerate", Rarity.RARE),
    WHITE_HORSE_KOHL("White Horse Kohl", Rarity.RARE),

    // Tier 5
    BIPOLAR_NANOFLAKE("Bipolar Nanoflake", Rarity.EPIC),
    CRYSTALLINE_ELECTRONIC_UNIT("Crystalline Electronic Unit", Rarity.EPIC),
    D32_STEEL("D32 Steel", Rarity.EPIC),
    NUCLEIC_CRYSTAL_SINTER("Nucleic Crystal Sinter", Rarity.EPIC),
    POLYMERIZATION_PREPARATION("Polymerization Preparation", Rarity.EPIC),
    REPHASIC_ENANTIOMER("Rephasic Enantiomer", Rarity.EPIC),

    // Trading
    PURE_GOLD("Pure Gold", Rarity.UNCOMMON),
    ORIGINIUM_SHARD("Originium Shard", Rarity.UNCOMMON),
    ORIGINIUM("Originium", Rarity.RARE),
    OROBERYL("Oroberyl", Rarity.RARE),
    ORUNDUM("Orundum", Rarity.RARE),
    ORIGEOMETRY("Origeometry", Rarity.EPIC),
    ORIGINITE_PRIME("Originite Prime", Rarity.EPIC);

    private static final Map<Material, RegistryObject<Item>> REGISTERED =
            new EnumMap<>(Material.class);

    private final String displayName;
    private final Rarity rarity;

    Material(String displayName, Rarity rarity) {
        this.displayName = displayName;
        this.rarity = rarity;
    }

    public String id() {
        return name().toLowerCase(Locale.ROOT);
    }

    public String displayName() {
        return displayName;
    }

    public Item item() {
        return REGISTERED.get(this).get();
    }

    static void registerAll() {
        for (Material material : values()) {
            REGISTERED.put(material, ModItems.ITEMS.register(material.id(),
                    () -> new Item(new Item.Properties().rarity(material.rarity))));
        }
    }
}
