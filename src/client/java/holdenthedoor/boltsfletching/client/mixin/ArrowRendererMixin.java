package holdenthedoor.boltsfletching.client.mixin;

import net.minecraft.client.renderer.entity.TippableArrowRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.Arrow;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TippableArrowRenderer.class)
public abstract class ArrowRendererMixin {

    @Unique
    private static final ResourceLocation CRUDE_ARROW_LOCATION =
            ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "textures/entity/projectiles/crude_arrow.png");

    @Inject(method = "getTextureLocation(Lnet/minecraft/world/entity/projectile/Arrow;)Lnet/minecraft/resources/ResourceLocation;", at = @At("HEAD"), cancellable = true)
    private void overrideCrudeArrowTexture(Arrow entity, CallbackInfoReturnable<ResourceLocation> cir) {
        // Only replace standard arrows (color == -1), leaving tipped potion arrows untouched
        if (entity.getColor() == -1) {
            cir.setReturnValue(CRUDE_ARROW_LOCATION);
        }
    }
}
