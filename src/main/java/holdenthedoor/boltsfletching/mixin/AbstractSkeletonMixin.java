package holdenthedoor.boltsfletching.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import holdenthedoor.boltsfletching.ModItems;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import net.minecraft.world.entity.monster.AbstractSkeleton;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractSkeleton.class)
public abstract class AbstractSkeletonMixin {

    @Shadow
    @Final
    private RangedBowAttackGoal<AbstractSkeleton> bowGoal;

    // 1. Allow Skeletons, Strays, and Bogged to recognize any BowItem as a valid ranged weapon
    @Inject(method = "canFireProjectileWeapon", at = @At("HEAD"), cancellable = true)
    private void allowCustomBows(ProjectileWeaponItem weapon, CallbackInfoReturnable<Boolean> cir) {
        if (weapon instanceof BowItem) {
            cir.setReturnValue(true);
        }
    }

    // 2. Replace hardcoded Items.BOW lookups with any BowItem
    @Redirect(
            method = {"reassessWeaponGoal", "performRangedAttack"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getWeaponHoldingHand(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/InteractionHand;"
            )
    )
    private InteractionHand findAnyBowHand(LivingEntity entity, Item item) {
        if (item == Items.BOW) {
            return entity.getMainHandItem().getItem() instanceof BowItem
                    ? InteractionHand.MAIN_HAND
                    : (entity.getOffhandItem().getItem() instanceof BowItem ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);
        }
        return ProjectileUtil.getWeaponHoldingHand(entity, item);
    }

    // 3. Scale Skeleton attack interval AND attack radius by equipped bow
    @Inject(method = "reassessWeaponGoal", at = @At("TAIL"))
    private void applyCustomBowDrawSpeedAndRange(CallbackInfo ci) {
        AbstractSkeleton self = (AbstractSkeleton) (Object) this;
        ItemStack held = self.getMainHandItem().getItem() instanceof BowItem
                ? self.getMainHandItem()
                : self.getOffhandItem();

        if (held.getItem() instanceof BowItem bowItem) {
            var stats = ModItems.getBowStats(bowItem);
            int baseInterval = self.level().getDifficulty() != Difficulty.HARD ? 40 : 20;
            int scaledInterval = Math.max(10, Math.round(baseInterval * (stats.critTicks() / 20.0F)));
            this.bowGoal.setMinAttackInterval(scaledInterval);

            if (bowItem == ModItems.LONG_BOW) {
                ((RangedBowAttackGoalAccessor) this.bowGoal).setAttackRadiusSqr(20.0F * 20.0F);
            } else if (bowItem == ModItems.SHORT_BOW) {
                ((RangedBowAttackGoalAccessor) this.bowGoal).setAttackRadiusSqr(9.0F * 9.0F);
            } else {
                ((RangedBowAttackGoalAccessor) this.bowGoal).setAttackRadiusSqr(15.0F * 15.0F);
            }
        }
    }

    // 4. Adjust vertical aim arc for Longbow (flatter) and Shortbow (steeper)
    @ModifyArg(
            method = "performRangedAttack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;shoot(DDDFF)V"
            ),
            index = 1
    )
    private double adjustBowAimArc(double originalY, @Local(argsOnly = true) LivingEntity target) {
        AbstractSkeleton self = (AbstractSkeleton) (Object) this;
        ItemStack held = self.getMainHandItem().getItem() instanceof BowItem
                ? self.getMainHandItem()
                : self.getOffhandItem();

        if (held.is(ModItems.LONG_BOW) || held.is(ModItems.SHORT_BOW)) {
            double dx = target.getX() - self.getX();
            double dz = target.getZ() - self.getZ();
            double horizDist = Math.sqrt(dx * dx + dz * dz);
            double rawDy = target.getY(0.3333333333333333) - (self.getY() + self.getEyeHeight() - 0.1);

            double arcFactor = held.is(ModItems.LONG_BOW) ? 0.045 : 0.36;
            return rawDy + horizDist * arcFactor;
        }
        return originalY;
    }

    // 5. Skeletons with longbows shoot a wide warning shot first
    @Unique
    private boolean hasFiredWarningShot = false;

    @ModifyArg(
            method = "performRangedAttack",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/projectile/AbstractArrow;shoot(DDDFF)V"
            ),
            index = 4 // The 'inaccuracy' float parameter
    )
    private float applyLongbowWarningShot(float originalInaccuracy) {
        AbstractSkeleton self = (AbstractSkeleton) (Object) this;
        if (!this.hasFiredWarningShot && self.getMainHandItem().is(ModItems.LONG_BOW)) {
            this.hasFiredWarningShot = true;
            return 14.0F;
        }
        return originalInaccuracy;
    }
}
