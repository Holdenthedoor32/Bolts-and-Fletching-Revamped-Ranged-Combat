package holdenthedoor.boltsfletching.arrow;

import holdenthedoor.boltsfletching.ModItems;
import holdenthedoor.boltsfletching.entity.StuckArrowHolder;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.Optional;

public class ArrowRecovery {

    public static final ResourceKey<Enchantment> SCAVENGER_ENCHANTMENT =
            ResourceKey.create(Registries.ENCHANTMENT, ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "scavenger"));

    public static void registerEvents() {
        ServerLivingEntityEvents.AFTER_DEATH.register((entity, damageSource) -> {
            if (!entity.level().isClientSide && entity instanceof StuckArrowHolder holder) {
                for (ItemStack stack : holder.boltsfletching$getStuckArrows()) {
                    if (!stack.isEmpty()) {
                        ItemEntity drop = new ItemEntity(
                                entity.level(),
                                entity.getX(),
                                entity.getY() + 0.5,
                                entity.getZ(),
                                stack.copy()
                        );
                        entity.level().addFreshEntity(drop);
                    }
                }
                holder.boltsfletching$clearStuckArrows();
            }
        });
    }

    public static void tryStoreArrowOnHit(LivingEntity target, AbstractArrow arrow, ItemStack arrowStack) {
        if (arrow.level().isClientSide || arrow.pickup != AbstractArrow.Pickup.ALLOWED) {
            return;
        }

        float recoveryChance = getRecoveryChance(arrowStack, arrow);
        if (recoveryChance <= 0.0F) {
            return;
        }
        if (recoveryChance < 1.0F && arrow.level().getRandom().nextFloat() >= recoveryChance) {
            return;
        }

        if (!target.isAlive()) {
            ItemEntity drop = new ItemEntity(
                    target.level(),
                    target.getX(),
                    target.getY() + 0.5,
                    target.getZ(),
                    arrowStack.copyWithCount(1)
            );
            target.level().addFreshEntity(drop);
            return;
        }

        if (target instanceof StuckArrowHolder holder) {
            holder.boltsfletching$addStuckArrow(arrowStack);
        }
    }

    private static float getRecoveryChance(ItemStack arrowStack, AbstractArrow arrow) {
        Item item = arrowStack.getItem();

        // 1. Netherite arrows always have a 100% recovery guarantee
        if (item == ModItems.NETHERITE_BROAD_ARROW
                || item == ModItems.NETHERITE_BODKIN_ARROW
                || item == ModItems.NETHERITE_SWALLOWTAIL_ARROW) {
            return 1.0F;
        }

        // 2. Scavenger I-III on the bow or crossbow (25% / 50% / 75%)
        ItemStack weapon = arrow.getWeaponItem();
        if (weapon != null && !weapon.isEmpty()) {
            Optional<Holder.Reference<Enchantment>> scavengerHolder = arrow.level()
                    .registryAccess()
                    .registryOrThrow(Registries.ENCHANTMENT)
                    .getHolder(SCAVENGER_ENCHANTMENT);

            if (scavengerHolder.isPresent()) {
                int level = EnchantmentHelper.getItemEnchantmentLevel(scavengerHolder.get(), weapon);
                if (level > 0) {
                    return Math.min(1.0F, level * 0.25F);
                }
            }
        }

        return 0.0F;
    }
}
