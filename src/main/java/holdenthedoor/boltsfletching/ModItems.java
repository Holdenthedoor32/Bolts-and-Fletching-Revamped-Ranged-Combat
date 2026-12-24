package holdenthedoor.boltsfletching;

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

    public static final Item EXAMPLE_BOW = register(
            new BowItem(new Item.Properties()
                    .durability(384)),
            "example_bow"
    );
    public static final Item DIAMOND_NUGGET = register(
            new BowItem(new Item.Properties()),
            "diamond_nugget"
    );

    /*-------- Arrowhead Types --------*/
    public static final Item IRON_ARROWHEAD_FRAGMENT = register(
            new BowItem(new Item.Properties()),
            "iron_arrowhead_fragment"
    );
    public static final Item DIAMOND_ARROWHEAD_FRAGMENT = register(
            new BowItem(new Item.Properties()),
            "diamond_arrowhead_fragment"
    );

    public static final Item FLINT_ARROWHEAD = register(
            new BowItem(new Item.Properties()),
            "flint_arrowhead"
    );
    public static final Item IRON_BROAD_ARROWHEAD = register(
            new BowItem(new Item.Properties()),
            "iron_broad_arrowhead"
    );
    public static final Item IRON_BODKIN_ARROWHEAD = register(
            new BowItem(new Item.Properties()),
            "iron_bodkin_arrowhead"
    );
    public static final Item IRON_SWALLOWTAIL_ARROWHEAD = register(
            new BowItem(new Item.Properties()),
            "iron_swallowtail_arrowhead"
    );
    public static final Item DIAMOND_BROAD_ARROWHEAD = register(
            new BowItem(new Item.Properties()),
            "diamond_broad_arrowhead"
    );
    public static final Item DIAMOND_BODKIN_ARROWHEAD = register(
            new BowItem(new Item.Properties()),
            "diamond_bodkin_arrowhead"
    );
    public static final Item DIAMOND_SWALLOWTAIL_ARROWHEAD = register(
            new BowItem(new Item.Properties()),
            "diamond_swallowtail_arrowhead"
    );

    public static void initialize() {
        // Add items to the Creative menu.

        /*
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup.accept(ModItems.EXAMPLE_ITEM));
         */

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.COMBAT)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.EXAMPLE_BOW));

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup
                        .accept(ModItems.DIAMOND_NUGGET));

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

        // Add items to the fuel registry to give fuel a tick-lasting value.
        /* FuelRegistry.INSTANCE.add(ModItems.EXAMPLE_ITEM, 300); */
        FuelRegistry.INSTANCE.add(ModItems.EXAMPLE_BOW, 300);

    }
}