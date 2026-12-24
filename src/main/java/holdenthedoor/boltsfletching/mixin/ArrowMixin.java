package holdenthedoor.boltsfletching.mixin;

import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Arrow.class)
public abstract class ArrowMixin extends AbstractArrow {

    protected ArrowMixin() {
        super(null, null);
    }

    @Inject(method = "<init>*", at = @At("RETURN"))
    private void setCrudeArrowDamage(CallbackInfo ci) {
        if (this.getPickupItemStackOrigin().is(Items.ARROW)) {
            this.setBaseDamage(0.5);
        }
    }
}
