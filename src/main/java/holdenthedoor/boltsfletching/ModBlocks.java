package holdenthedoor.boltsfletching;

import holdenthedoor.boltsfletching.BoltsAndFletching;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public class ModBlocks {
    public static Block register(Block block, String name, boolean shouldRegisterItem) {
        // Register the block and its item.
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath(BoltsAndFletching.MOD_ID, name);

        // Sometimes, you may not want to register an item for the block.
        // Eg: if it's a technical block like `minecraft:air` or `minecraft:end_gateway`
        if (shouldRegisterItem) {
            BlockItem blockItem = new BlockItem(block, new Item.Properties());
            Registry.register(BuiltInRegistries.ITEM, id, blockItem);
        }

        return Registry.register(BuiltInRegistries.BLOCK, id, block);

    }

    // *------ Place registered blocks here ------*
    /*
    Example block below:

    public static final Block EXAMPLE_BLOCK = register(
            new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.GRASS_BLOCK)
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)),
            "example_block",
            true
    );
     */

    public static void initialize() {

        // Add blocks to the Creative menu.
        /*
        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.INGREDIENTS)
                .register((itemGroup) -> itemGroup.accept(ModBlocks.EXAMPLE_BLOCK.asItem()));
         */

        // Add blocks to the fuel registry to give fuel a tick-lasting value.
        /*
        FuelRegistry.INSTANCE.add(ModBlocks.EXAMPLE_BLOCK, 300);
         */
    }

}