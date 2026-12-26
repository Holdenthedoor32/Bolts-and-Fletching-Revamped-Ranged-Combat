package holdenthedoor.boltsfletching;

import holdenthedoor.boltsfletching.entity.ModEntities;
import holdenthedoor.boltsfletching.menu.FletchingMenu;
import holdenthedoor.boltsfletching.recipe.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class BoltsAndFletching implements ModInitializer {
	public static final String MOD_ID = "bolts-and-fletching";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		// Initialize all modded items and recipes and custom arrows and weapons.
		ModBlocks.initialize();
		ModItems.initialize();
		ModRecipes.register();
		ModEntities.initialize();

		// Detect if the player is clicking on the Fletching Table
		UseBlockCallback.EVENT.register((player, level, hand, hitResult) -> {
			if (level.getBlockState(hitResult.getBlockPos()).is(Blocks.FLETCHING_TABLE)) {
				if (!level.isClientSide) {
					player.openMenu(new SimpleMenuProvider(
							(containerId, playerInventory, p) -> new FletchingMenu(
									containerId,
									playerInventory,
									ContainerLevelAccess.create(level, hitResult.getBlockPos())
							),
							Component.translatable("container.fletching")
					));
				}
				return InteractionResult.SUCCESS;
			}
			return InteractionResult.PASS;
		});

		// Detect if the player is being hit while charging a crossbow and cancel the charge.
		ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, baseDamageTaken, damageTaken, blocked) -> {
			if (!blocked && damageTaken > 0.0F && entity.isUsingItem()) {
				if (entity.getUseItem().getItem() instanceof CrossbowItem) {
					entity.stopUsingItem();
				}
			}
		});

		LOGGER.info("Hello Fabric world!");

	}
	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}