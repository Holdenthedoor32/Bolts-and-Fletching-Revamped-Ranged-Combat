package holdenthedoor.boltsfletching;

import holdenthedoor.boltsfletching.arrow.ArrowStats;
import holdenthedoor.boltsfletching.arrow.CustomArrowItem;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;

public class ModItems {
    public static Item register(Item item, String id) {
        // Create the identifier for the item.
        ResourceLocation itemID = ResourceLocation.fromNamespaceAndPath(BoltsAndFletching.MOD_ID, id);
        // Return the registered item!
        return Registry.register(BuiltInRegistries.ITEM, itemID, item);
    }

    public static final Item DIAMOND_NUGGET = register(
            new Item(new Item.Properties()),
            "diamond_nugget"
    );

    /*-------- Bow Types --------*/
    public static final Item RECURVE_BOW = register(
            new BowItem(new Item.Properties()
                    .durability(384)),
            "recurve_bow"
    );

    public static final Item LONG_BOW = register(
            new BowItem(new Item.Properties()
                    .durability(326)),
            "long_bow"
    );

    public static final Item SHORT_BOW = register(
            new BowItem(new Item.Properties()
                    .durability(348)),
            "short_bow"
    );

    /*-------- ALL BOW STATS CHANGE HERE --------*/
    public record BowStats(
            int critTicks,                // Ticks to reach 100% full draw & crit (Vanilla = 20)
            int shakeThreshold,           // Ticks held before overdraw shake & fatigue begin (0 = disabled)
            float maxVelocity,            // Velocity multiplier at full draw (Vanilla = 3.0F)
            double bonusBaseDamage,       // Flat damage added to arrow's base damage before velocity (Vanilla = 0.0F)
            float inaccuracy,             // Spread/bloom in degrees (Vanilla = 1.0F; lower = more accurate)
            float maxFatigueSpread,       // Max extra inaccuracy added at full overdraw fatigue
            float releasePitch,           // Sound pitch modifier when fired (Vanilla = 1.0F)
            float drawSpeedMultiplier,    // Movement penalty when holding a bow, (Vanilla = 0.2F, 20% movement)
            float airDrag,                // Air drag on the arrow (Vanilla = 0.99F (1% air drag))
            float waterDrag,              // Water drag on the arrow (Vanilla = 0.6F (40% water drag))
            float velocityDamageExponent, // Changes the arrow drop-off damage when it slows in velocity (Vanilla = 1.0F, <1 = less damage drop-off)
            double mountedBonusDamage     // Adds bonus damage when on horseback (Vanilla = 0.0F)
    ) {}

    public static final BowStats DEFAULT_BOW_STATS = new BowStats(20, 60, 3.0F, 0.0, 1.0F, 1.0F, 1.0F, 0.2F, 0.99F, 0.6F, 1.0F, 0.0);
    public static final BowStats SHORT_BOW_STATS   = new BowStats(13, 0, 2.15F,  0.5, 1.375F, 0.0F, 1.5F, .775F, 0.92F, 0.4F, 0.25F, 0.0);
    public static final BowStats RECURVE_BOW_STATS = new BowStats(22, 45, 2.8F, 0.5, 0.95F, 15.0F, 1.1F, 0.325F, 0.96F, 0.55F, 1.0F, 1.5);
    public static final BowStats LONG_BOW_STATS    = new BowStats(38, 61, 3.5F, 0.0, 0.6F, 15.0F, 0.6F, 0.125F, 0.995F, 0.75F, 1.0F, 0.0);

    public static BowStats getBowStats(Item item) {
        if (item == SHORT_BOW)   return SHORT_BOW_STATS;
        if (item == RECURVE_BOW) return RECURVE_BOW_STATS;
        if (item == LONG_BOW)    return LONG_BOW_STATS;
        return DEFAULT_BOW_STATS;
    }

    /*-------- Crossbow Types --------*/

    public static final Item HUNTING_CROSSBOW = register(
            new CrossbowItem(new Item.Properties()
                    .durability(362)),
            "hunting_crossbow"
    );

    public static final Item ARBALEST_CROSSBOW = register(
            new CrossbowItem(new Item.Properties()
                    .durability(525)),
            "arbalest_crossbow"
    );

    /*-------- ALL CROSSBOW STATS CHANGE HERE --------*/
    public record CrossbowStats(
            int chargeTicks,              // Base ticks to load (Vanilla = 25)
            float arrowVelocity,          // Initial velocity for arrows (Vanilla = 3.15F)
            float fireworkVelocity,       // Initial velocity for fireworks (Vanilla = 1.6F)
            double bonusBaseDamage,       // Flat damage added to arrow's base damage before velocity (Vanilla = 0.0)
            double stealthBonusDamage,    // Flat damaged added when target hasn't noticed the player (Vanilla = 0.0)
            float inaccuracy,             // Spread/bloom in degrees (Vanilla = 1.0F; lower = more accurate)
            float releasePitch,           // Sound pitch modifier when fired (Vanilla = 1.0F)
            float drawSpeedMultiplier,    // Movement penalty while loading a crossbow (Vanilla = 0.2F, 20% movement)
            float airDrag,                // Air drag on the arrow (Vanilla = 0.99F)
            float waterDrag,              // Water drag on the arrow (Vanilla = 0.6F)
            float velocityDamageExponent  // Changes arrow drop-off damage as it slows (Vanilla = 1.0F)
    ) {}

    public static final CrossbowStats DEFAULT_CROSSBOW_STATS  = new CrossbowStats(25, 3.15F, 1.6F, 0.0, 0.0, 1.0F, 1.0F, 0.2F, 0.99F, 0.6F, 1.0F);
    public static final CrossbowStats HUNTING_CROSSBOW_STATS  = new CrossbowStats(20, 3.15F, 1.6F, 0.0, 4.0, 0.9F, 1.1F, 0.425F, 0.95F, 0.6F, 0.85F);
    public static final CrossbowStats ARBALEST_CROSSBOW_STATS  = new CrossbowStats(47, 4.00F, 2.5F, 0.0, 0.0, 2.2F, 0.45F, 0.0F, 0.9975F, 0.8F, 1.0F);

    public static CrossbowStats getCrossbowStats(Item item) {
        if (item == HUNTING_CROSSBOW)  return HUNTING_CROSSBOW_STATS;
        if (item == ARBALEST_CROSSBOW) return ARBALEST_CROSSBOW_STATS;
        return DEFAULT_CROSSBOW_STATS;
    }

    /*-------- Arrowhead Types --------*/
    public static final Item IRON_ARROWHEAD_FRAGMENT = register(
            new Item(new Item.Properties()),
            "iron_arrowhead_fragment"
    );
    public static final Item DIAMOND_ARROWHEAD_FRAGMENT = register(
            new Item(new Item.Properties()),
            "diamond_arrowhead_fragment"
    );

    public static final Item FLINT_ARROWHEAD = register(
            new Item(new Item.Properties()),
            "flint_arrowhead"
    );
    public static final Item IRON_BROAD_ARROWHEAD = register(
            new Item(new Item.Properties()),
            "iron_broad_arrowhead"
    );
    public static final Item IRON_BODKIN_ARROWHEAD = register(
            new Item(new Item.Properties()),
            "iron_bodkin_arrowhead"
    );
    public static final Item IRON_SWALLOWTAIL_ARROWHEAD = register(
            new Item(new Item.Properties()),
            "iron_swallowtail_arrowhead"
    );
    public static final Item DIAMOND_BROAD_ARROWHEAD = register(
            new Item(new Item.Properties()),
            "diamond_broad_arrowhead"
    );
    public static final Item DIAMOND_BODKIN_ARROWHEAD = register(
            new Item(new Item.Properties()),
            "diamond_bodkin_arrowhead"
    );
    public static final Item DIAMOND_SWALLOWTAIL_ARROWHEAD = register(
            new Item(new Item.Properties()),
            "diamond_swallowtail_arrowhead"
    );

    /*-------- Arrow Types --------*/
    public static final Item IRON_BROAD_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(3.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/iron_broad_arrow.png"))
            ),
            "iron_broad_arrow"
    );
    public static final Item IRON_BODKIN_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(3.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/iron_bodkin_arrow.png"))
            ),
            "iron_bodkin_arrow"
    );
    public static final Item IRON_SWALLOWTAIL_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(3.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/iron_swallowtail_arrow.png"))
            ),
            "iron_swallowtail_arrow"
    );
    public static final Item DIAMOND_BROAD_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(5.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/diamond_broad_arrow.png"))
            ),
            "diamond_broad_arrow"
    );
    public static final Item DIAMOND_BODKIN_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(5.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/diamond_bodkin_arrow.png"))
            ),
            "diamond_bodkin_arrow"
    );
    public static final Item DIAMOND_SWALLOWTAIL_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(5.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/diamond_swallowtail_arrow.png"))
            ),
            "diamond_swallowtail_arrow"
    );

    public static void initialize() {
        // Add items to the Creative menu.

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_NUGGET));

        /*-------- Bow Types --------*/
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.RECURVE_BOW));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.LONG_BOW));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.SHORT_BOW));

        /*-------- Bow Types --------*/
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.HUNTING_CROSSBOW));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.ARBALEST_CROSSBOW));

        /*-------- Arrowhead Types --------*/
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.IRON_ARROWHEAD_FRAGMENT));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_ARROWHEAD_FRAGMENT));

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.FLINT_ARROWHEAD));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.IRON_BROAD_ARROWHEAD));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.IRON_BODKIN_ARROWHEAD));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.IRON_SWALLOWTAIL_ARROWHEAD));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_BROAD_ARROWHEAD));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_BODKIN_ARROWHEAD));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_SWALLOWTAIL_ARROWHEAD));

        /*-------- Arrow Types --------*/
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.IRON_BROAD_ARROW));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.IRON_BODKIN_ARROW));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.IRON_SWALLOWTAIL_ARROW));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_BROAD_ARROW));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_BODKIN_ARROW));
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_SWALLOWTAIL_ARROW));

        // Add items to the fuel registry to give fuel a tick-lasting value.
        FuelRegistry.INSTANCE.add(ModItems.RECURVE_BOW, 300);
        FuelRegistry.INSTANCE.add(ModItems.LONG_BOW, 300);
        FuelRegistry.INSTANCE.add(ModItems.SHORT_BOW, 300);
        FuelRegistry.INSTANCE.add(ModItems.HUNTING_CROSSBOW, 300);
        FuelRegistry.INSTANCE.add(ModItems.ARBALEST_CROSSBOW, 300);
    }
}