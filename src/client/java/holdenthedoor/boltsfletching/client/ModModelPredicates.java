package holdenthedoor.boltsfletching.client;

import holdenthedoor.boltsfletching.ModItems;
import holdenthedoor.boltsfletching.arrow.CustomArrowItem;
import holdenthedoor.boltsfletching.entity.CustomArrowEntity;
import holdenthedoor.boltsfletching.entity.ModEntities;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.minecraft.client.renderer.entity.ArrowRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import org.jetbrains.annotations.NotNull;

public class ModModelPredicates {
    public static void registerModelPredicates() {

        //register any bows here
        registerCustomBow(ModItems.RECURVE_BOW);
        registerCustomBow(ModItems.LONG_BOW);
        registerCustomBow(ModItems.SHORT_BOW);
        registerCustomCrossbow(ModItems.HUNTING_CROSSBOW);
        registerCustomCrossbow(ModItems.ARBALEST_CROSSBOW);

        //arrow code:
        EntityRendererRegistry.register(ModEntities.CUSTOM_ARROW, context -> new ArrowRenderer<>(context) {
            private static final ResourceLocation FALLBACK_TEXTURE =
                    ResourceLocation.withDefaultNamespace("textures/entity/projectiles/arrow.png");

            @Override
            public @NotNull ResourceLocation getTextureLocation(CustomArrowEntity entity) {
                if (entity.getSyncedItemStack().getItem() instanceof CustomArrowItem customArrow) {
                    return customArrow.getStats().texture();
                }
                return FALLBACK_TEXTURE;
            }
        });
    }

    private static void registerCustomBow(Item item) {
        ItemProperties.register(item, ResourceLocation.withDefaultNamespace("pull"), (stack, world, entity, seed) -> {
            if (entity == null) {
                return 0.0F;
            } else {
                return entity.getUseItem() != stack ? 0.0F : (float)(stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / (float) ModItems.getBowStats(item).critTicks();
            }
        });
        ItemProperties.register(
                item,
                ResourceLocation.withDefaultNamespace("pulling"),
                (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack ? 1.0F : 0.0F
        );
    }
    private static void registerCustomCrossbow(Item item) {
        ItemProperties.register(item, ResourceLocation.withDefaultNamespace("pull"), (stack, world, entity, seed) -> {
            if (entity == null) {
                return 0.0F;
            } else {
                return CrossbowItem.isCharged(stack) ? 0.0F : (float)(stack.getUseDuration(entity) - entity.getUseItemRemainingTicks()) / (float) CrossbowItem.getChargeDuration(stack, entity);
            }
        });
        ItemProperties.register(
                item,
                ResourceLocation.withDefaultNamespace("pulling"),
                (stack, world, entity, seed) -> entity != null && entity.isUsingItem() && entity.getUseItem() == stack && !CrossbowItem.isCharged(stack) ? 1.0F : 0.0F
        );
        ItemProperties.register(
                item,
                ResourceLocation.withDefaultNamespace("charged"),
                (stack, world, entity, seed) -> CrossbowItem.isCharged(stack) ? 1.0F : 0.0F
        );
        ItemProperties.register(
                item,
                ResourceLocation.withDefaultNamespace("firework"),
                (stack, world, entity, seed) -> {
                    ChargedProjectiles chargedProjectiles = stack.get(DataComponents.CHARGED_PROJECTILES);
                    return chargedProjectiles != null && chargedProjectiles.contains(Items.FIREWORK_ROCKET) ? 1.0F : 0.0F;
                }
        );
    }
}
