package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.entity.ArrowDragHolder;
import net.minecraft.world.entity.projectile.AbstractArrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractArrow.class)
public abstract class ArrowDragMixin implements ArrowDragHolder {

    @Unique
    private float customAirDrag = 0.99F; // Vanilla default (1% loss per tick)

    @Unique
    private float customWaterDrag = 0.6F; // Vanilla default (40% loss per tick)

    @Override
    public void boltsfletching$setCustomDrag(float airDrag, float waterDrag) {
        this.customAirDrag = airDrag;
        this.customWaterDrag = waterDrag;
    }

    @ModifyConstant(method = "tick", constant = @Constant(floatValue = 0.99F))
    private float applyCustomAirDrag(float originalAirDrag) {
        return this.customAirDrag;
    }

    @Inject(method = "getWaterInertia", at = @At("HEAD"), cancellable = true)
    private void applyCustomWaterDrag(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(this.customWaterDrag);
    }
}
