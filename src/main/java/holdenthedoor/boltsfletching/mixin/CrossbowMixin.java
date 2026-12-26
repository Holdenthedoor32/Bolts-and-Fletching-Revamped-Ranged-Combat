package holdenthedoor.boltsfletching.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import holdenthedoor.boltsfletching.ModItems;
import holdenthedoor.boltsfletching.ModItems.CrossbowStats;
import holdenthedoor.boltsfletching.entity.ArrowDragHolder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ChargedProjectiles;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CrossbowItem.class)
public class CrossbowMixin {

    // 1. Custom charge duration (Quick Charge enchantment still scales off this automatically!)
    @Inject(method = "getChargeDuration", at = @At("HEAD"), cancellable = true)
    private static void applyCustomChargeDuration(ItemStack stack, LivingEntity entity, CallbackInfoReturnable<Integer> cir) {
        CrossbowStats stats = ModItems.getCrossbowStats(stack.getItem());
        if (stats != ModItems.DEFAULT_CROSSBOW_STATS) {
            float seconds = EnchantmentHelper.modifyCrossbowChargingTime(stack, entity, stats.chargeTicks() / 20.0F);
            cir.setReturnValue(Mth.floor(seconds * 20.0F));
        }
    }

    // 2. Custom arrow & firework velocity
    @ModifyArg(
            method = "performShooting",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/CrossbowItem;shoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/world/entity/LivingEntity;)V"
            ),
            index = 5 // The 'velocity' float parameter in ProjectileWeaponItem#shoot
    )
    private float applyCustomVelocity(float originalVelocity, @Local(argsOnly = true) ItemStack weapon) {
        CrossbowStats stats = ModItems.getCrossbowStats(weapon.getItem());
        if (stats == ModItems.DEFAULT_CROSSBOW_STATS) {
            return originalVelocity;
        }
        ChargedProjectiles charged = weapon.get(DataComponents.CHARGED_PROJECTILES);
        boolean isFirework = charged != null && charged.contains(Items.FIREWORK_ROCKET);
        return isFirework ? stats.fireworkVelocity() : stats.arrowVelocity();
    }

    // 3. Custom inaccuracy
    @ModifyArg(
            method = "performShooting",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/CrossbowItem;shoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/world/entity/LivingEntity;)V"
            ),
            index = 6 // The 'inaccuracy' float parameter in ProjectileWeaponItem#shoot
    )
    private float applyCustomInaccuracy(float originalInaccuracy, @Local(argsOnly = true) ItemStack weapon) {
        return ModItems.getCrossbowStats(weapon.getItem()).inaccuracy();
    }

    // 4. Custom release sound pitch when firing
    @ModifyArg(
            method = "shootProjectile",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
            ),
            index = 7 // The 'pitch' float parameter in Level#playSound
    )
    private float applyCustomReleaseSoundPitch(float originalPitch) {
        ItemStack crossbowStack = CURRENT_CROSSBOW.get();
        return originalPitch * ModItems.getCrossbowStats(crossbowStack.getItem()).releasePitch();
    }

    // 5. Bonus base damage + custom air/water drag applied to the spawned arrow entity
    @Unique
    private static final ThreadLocal<ItemStack> CURRENT_CROSSBOW = ThreadLocal.withInitial(() -> ItemStack.EMPTY);

    @Inject(method = "performShooting", at = @At("HEAD"))
    private void captureCrossbowStack(
            Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon,
            float velocity, float inaccuracy, @Nullable LivingEntity target, CallbackInfo ci
    ) {
        CURRENT_CROSSBOW.set(weapon);
    }

    @Inject(method = "performShooting", at = @At("RETURN"))
    private void clearCrossbowStack(
            Level level, LivingEntity shooter, InteractionHand hand, ItemStack weapon,
            float velocity, float inaccuracy, @Nullable LivingEntity target, CallbackInfo ci
    ) {
        CURRENT_CROSSBOW.remove();
    }

    @Inject(
            method = "shootProjectile",
            at = @At("TAIL")
    )
    private void applyArrowCrossbowModifiers(
            LivingEntity shooter,
            Projectile projectile,
            int index,
            float velocity,
            float inaccuracy,
            float angle,
            @Nullable LivingEntity target,
            CallbackInfo ci
    ) {
        if (projectile instanceof AbstractArrow arrow) {
            ItemStack crossbowStack = CURRENT_CROSSBOW.get();
            CrossbowStats stats = ModItems.getCrossbowStats(crossbowStack.getItem());

            if (stats.bonusBaseDamage() != 0.0) {
                arrow.setBaseDamage(arrow.getBaseDamage() + stats.bonusBaseDamage());
            }

            if (arrow instanceof ArrowDragHolder dragHolder) {
                dragHolder.boltsfletching$setCustomDrag(
                        stats.airDrag(),
                        stats.waterDrag(),
                        stats.arrowVelocity(),
                        stats.velocityDamageExponent()
                );
            }
        }
    }
}
