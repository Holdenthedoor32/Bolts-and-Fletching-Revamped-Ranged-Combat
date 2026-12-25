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
                    .durability(384)),
            "long_bow"
    );

    public static final Item SHORT_BOW = register(
            new BowItem(new Item.Properties()
                    .durability(384)),
            "short_bow"
    );

    public static int getShakeThreshold(Item item) {
        if (item == SHORT_BOW) {
            return 80; // 4 seconds
        } else if (item == RECURVE_BOW) {
            return 88; // 4.4 seconds
        } else if (item == LONG_BOW) {
            return 88; // 4.4 seconds
        }
        return -1;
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
                    ArrowStats.of(2.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/iron_broad_arrow.png"))
            ),
            "iron_broad_arrow"
    );
    public static final Item IRON_BODKIN_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(2.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/iron_bodkin_arrow.png"))
            ),
            "iron_bodkin_arrow"
    );
    public static final Item IRON_SWALLOWTAIL_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(2.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/iron_swallowtail_arrow.png"))
            ),
            "iron_swallowtail_arrow"
    );
    public static final Item DIAMOND_BROAD_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(2.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/diamond_broad_arrow.png"))
            ),
            "diamond_broad_arrow"
    );
    public static final Item DIAMOND_BODKIN_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(2.0,
                            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching",
                                    "textures/entity/projectiles/diamond_bodkin_arrow.png"))
            ),
            "diamond_bodkin_arrow"
    );
    public static final Item DIAMOND_SWALLOWTAIL_ARROW = register(
            new CustomArrowItem(
                    new Item.Properties(),
                    ArrowStats.of(2.0,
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
        /* FuelRegistry.INSTANCE.add(ModItems.EXAMPLE_ITEM, 300); */
        FuelRegistry.INSTANCE.add(ModItems.RECURVE_BOW, 300);
        FuelRegistry.INSTANCE.add(ModItems.LONG_BOW, 300);
        FuelRegistry.INSTANCE.add(ModItems.SHORT_BOW, 300);


    }
}