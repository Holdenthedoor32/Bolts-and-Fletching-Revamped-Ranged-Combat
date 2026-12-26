package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.entity.ArrowDragHolder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractArrow.class)
public abstract class ArrowDragMixin implements ArrowDragHolder {

    @Shadow
    private double baseDamage;

    @Unique
    private float customAirDrag = 0.99F;

    @Unique
    private float customWaterDrag = 0.6F;

    @Unique
    private float referenceMaxVelocity = 3.0F;

    @Unique
    private float velocityDamageExponent = 1.0F;

    @Unique
    private double stealthBonusDamage = 0.0;

    @Unique
    private double savedBaseDamage = -1.0;

    @Override
    public void boltsfletching$setCustomDrag(float airDrag, float waterDrag, float maxVelocity, float velocityDamageExponent) {
        this.customAirDrag = airDrag;
        this.customWaterDrag = waterDrag;
        this.referenceMaxVelocity = maxVelocity;
        this.velocityDamageExponent = velocityDamageExponent;
    }

    @Override
    public void boltsfletching$setStealthBonusDamage(double stealthBonusDamage) {
        this.stealthBonusDamage = stealthBonusDamage;
    }

    @ModifyConstant(method = "tick", constant = @Constant(floatValue = 0.99F))
    private float applyCustomAirDrag(float originalAirDrag) {
        return this.customAirDrag;
    }

    @Inject(method = "getWaterInertia", at = @At("HEAD"), cancellable = true)
    private void applyCustomWaterDrag(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(this.customWaterDrag);
    }

    @Redirect(
            method = "onHitEntity",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/phys/Vec3;length()D"
            )
    )
    private double applyConcaveVelocityDamageCurve(Vec3 velocityVec) {
        double speed = velocityVec.length();
        if (this.velocityDamageExponent != 1.0F && this.referenceMaxVelocity > 0.0F && speed > 0.0) {
            double speedRatio = Math.min(speed / this.referenceMaxVelocity, 1.0);
            double curvedRatio = Math.pow(speedRatio, this.velocityDamageExponent);
            return curvedRatio * this.referenceMaxVelocity;
        }
        return speed;
    }

    @Inject(method = "onHitEntity", at = @At("HEAD"))
    private void applyStealthBonusOnHit(EntityHitResult result, CallbackInfo ci) {
        this.savedBaseDamage = -1.0;
        if (this.stealthBonusDamage <= 0.0) return;

        AbstractArrow self = (AbstractArrow) (Object) this;
        Entity target = result.getEntity();
        Entity owner = self.getOwner();

        if (target instanceof Mob mob && owner instanceof LivingEntity shooter) {
            if (mob.getTarget() != shooter) {
                double effectiveSpeed = applyConcaveVelocityDamageCurve(self.getDeltaMovement());
                if (effectiveSpeed > 0.0) {
                    this.savedBaseDamage = this.baseDamage;
                    this.baseDamage += this.stealthBonusDamage / effectiveSpeed;
                    if (shooter instanceof ServerPlayer serverPlayer) {
                        serverPlayer.playNotifySound(
                                SoundEvents.ARROW_HIT_PLAYER,
                                SoundSource.PLAYERS,
                                0.5F,
                                1.25F
                        );
                    }
                }
            }
        }
    }

    @Inject(method = "onHitEntity", at = @At("RETURN"))
    private void restoreBaseDamageAfterHit(EntityHitResult result, CallbackInfo ci) {
        if (this.savedBaseDamage >= 0.0) {
            this.baseDamage = this.savedBaseDamage;
            this.savedBaseDamage = -1.0;
        }
    }
}
