package holdenthedoor.boltsfletching.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import holdenthedoor.boltsfletching.ModItems;
import holdenthedoor.boltsfletching.ModItems.BowStats;
import holdenthedoor.boltsfletching.entity.ArrowDragHolder;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(BowItem.class)
public class BowMixin {

    // 1. Custom draw speed & critical charge threshold
    @Redirect(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BowItem;getPowerForTime(I)F"
            )
    )
    private float applyCustomDrawTime(int chargeTicks, @Local(argsOnly = true) ItemStack stack) {
        int critTicks = ModItems.getBowStats(stack.getItem()).critTicks();
        float power = (float) chargeTicks / (float) critTicks;
        power = (power * power + power * 2.0F) / 3.0F;
        return Math.min(power, 1.0F);
    }

    // 2. Custom maximum arrow velocity
    @ModifyArg(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BowItem;shoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/world/entity/LivingEntity;)V"
            ),
            index = 5 // The 'velocity' float parameter in BowItem#shoot
    )
    private float applyCustomVelocity(float originalVelocity, @Local(argsOnly = true) ItemStack stack) {
        float power = originalVelocity / 3.0F;
        return power * ModItems.getBowStats(stack.getItem()).maxVelocity();
    }

    // 3. Custom base inaccuracy + your existing overdraw fatigue bloom
    @ModifyArg(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/BowItem;shoot(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/ItemStack;Ljava/util/List;FFZLnet/minecraft/world/entity/LivingEntity;)V"
            ),
            index = 6 // The 'inaccuracy' float parameter in BowItem#shoot
    )
    private float applyFatigueInaccuracy(
            float originalInaccuracy,
            @Local(argsOnly = true) ItemStack stack,
            @Local(argsOnly = true) LivingEntity entity,
            @Local(argsOnly = true) int timeLeft
    ) {
        BowStats stats = ModItems.getBowStats(stack.getItem());

        // If on horseback, accuracy is 100%
        if (stats.mountedBonusDamage() != 0.0 && entity.getVehicle() instanceof AbstractHorse) {
            return 0.0F;
        }

        float inaccuracy = stats.inaccuracy();

        int thresholdTicks = stats.shakeThreshold();
        if (thresholdTicks > 0) {
            int heldTicks = stack.getUseDuration(entity) - timeLeft;
            if (heldTicks > thresholdTicks) {
                float overdrawTicks = heldTicks - thresholdTicks;
                float intensity = Mth.clamp(overdrawTicks / 60.0F, 0.0F, 1.0F);
                inaccuracy += (intensity * stats.maxFatigueSpread());
            }
        }
        return inaccuracy;
    }

    // 4. Custom release sound pitch
    @ModifyArg(
            method = "releaseUsing",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"
            ),
            index = 7 // The 'pitch' float parameter in Level#playSound
    )
    private float applyCustomReleaseSoundPitch(float originalPitch, @Local(argsOnly = true) ItemStack stack) {
        return originalPitch * ModItems.getBowStats(stack.getItem()).releasePitch();
    }

    // 5. Bonus base damage + mounted bonus damage + custom air/water drag applied to the spawned arrow entity
    @Unique
    private static final ThreadLocal<ItemStack> CURRENT_BOW = ThreadLocal.withInitial(() -> ItemStack.EMPTY);

    @Inject(method = "releaseUsing", at = @At("HEAD"))
    private void captureBowStack(ItemStack stack, Level level, LivingEntity entity, int timeLeft, CallbackInfo ci) {
        CURRENT_BOW.set(stack);
    }

    @Inject(method = "releaseUsing", at = @At("RETURN"))
    private void clearBowStack(ItemStack stack, Level level, LivingEntity entity, int timeLeft, CallbackInfo ci) {
        CURRENT_BOW.remove();
    }

    @Inject(
            method = "shootProjectile",
            at = @At("TAIL")
    )
    private void applyArrowBowModifiers(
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
            ItemStack bowStack = CURRENT_BOW.get();
            BowStats stats = ModItems.getBowStats(bowStack.getItem());

            double totalBonusDamage = stats.bonusBaseDamage();
            if (stats.mountedBonusDamage() != 0.0 && shooter.getVehicle() instanceof AbstractHorse) {
                totalBonusDamage += stats.mountedBonusDamage();
            }

            if (totalBonusDamage != 0.0) {
                arrow.setBaseDamage(arrow.getBaseDamage() + totalBonusDamage);
            }

            if (arrow instanceof ArrowDragHolder dragHolder) {
                dragHolder.boltsfletching$setCustomDrag(stats.airDrag(), stats.waterDrag(), stats.maxVelocity(), stats.velocityDamageExponent());
            }
        }
    }
}
