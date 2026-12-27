package holdenthedoor.boltsfletching;

import holdenthedoor.boltsfletching.arrow.ArrowRecovery;
import holdenthedoor.boltsfletching.component.ModDataComponents;
import holdenthedoor.boltsfletching.entity.ModEntities;
import holdenthedoor.boltsfletching.menu.FletchingMenu;
import holdenthedoor.boltsfletching.menu.ModMenuTypes;
import holdenthedoor.boltsfletching.quiver.QuiverNetworking;
import holdenthedoor.boltsfletching.recipe.ModRecipes;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.minecraft.world.entity.monster.piglin.AbstractPiglin;
import net.minecraft.world.entity.raid.Raider;

public class BoltsAndFletching implements ModInitializer {
	public static final String MOD_ID = "bolts-and-fletching";

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {

		// Initialize all modded items and recipes and custom arrows and weapons and the quiver.
		ModBlocks.initialize();
		ModItems.initialize();
		ModRecipes.register();
		ModEntities.initialize();
		ArrowRecovery.registerEvents();
		ModMenuTypes.register();
		QuiverNetworking.register();
		ModDataComponents.register();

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

		// Replaces vanilla Bows and Crossbows in all chest loot, fishing, bartering, and mob drops
		ServerEntityEvents.ENTITY_LOAD.register((entity, world) -> {
			if (entity instanceof LivingEntity living) {
				ItemStack mainHand = living.getMainHandItem();

				// 1. Crossbow Spawns: Raid Captains get Arbalest, Piglins have 5% Arbalest chance, rest get Hunting Crossbow
				if (mainHand.is(Items.CROSSBOW)) {
					boolean isRaidCaptain = entity instanceof Raider raider && raider.isPatrolLeader();
					boolean isPiglinArbalest = entity instanceof AbstractPiglin && world.getRandom().nextFloat() < 0.05F;

					Item replacementCrossbow = (isRaidCaptain || isPiglinArbalest)
							? ModItems.ARBALEST_CROSSBOW
							: ModItems.HUNTING_CROSSBOW;

					living.setItemSlot(EquipmentSlot.MAINHAND, mainHand.transmuteCopy(replacementCrossbow));
				}

				// 2. Bow Spawns: 10% Longbow (with 32-block detection range), 45% Recurve, 45% Shortbow
				else if (mainHand.is(Items.BOW)) {
					float roll = world.getRandom().nextFloat();
					Item replacementBow = roll < 0.12F ? ModItems.LONG_BOW
							: (roll < 0.55F ? ModItems.RECURVE_BOW : ModItems.SHORT_BOW);

					living.setItemSlot(EquipmentSlot.MAINHAND, mainHand.transmuteCopy(replacementBow));

					if (replacementBow == ModItems.LONG_BOW) {
						var followRange = living.getAttribute(Attributes.FOLLOW_RANGE);
						if (followRange != null) {
							followRange.setBaseValue(25.0); // Vanilla skeleton default is 16.0
						}
					}
				}
			}
		});

		LOGGER.info("Hello Fabric world!");

	}
	public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}