package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.entity.ArrowDragHolder;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractArrow.class)
public abstract class ArrowDragMixin implements ArrowDragHolder {

    @Unique
    private float customAirDrag = 0.99F; // Vanilla default (1% loss per tick)

    @Unique
    private float customWaterDrag = 0.6F; // Vanilla default (40% loss per tick)

    @Unique
    private float referenceMaxVelocity = 3.0F;

    @Unique
    private float velocityDamageExponent = 1.0F; // 1.0F = normal linear vanilla damage scaling

    @Override
    public void boltsfletching$setCustomDrag(float airDrag, float waterDrag, float maxVelocity, float velocityDamageExponent) {
        this.customAirDrag = airDrag;
        this.customWaterDrag = waterDrag;
        this.referenceMaxVelocity = maxVelocity;
        this.velocityDamageExponent = velocityDamageExponent;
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
}
