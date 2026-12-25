package holdenthedoor.boltsfletching.client.mixin;

import holdenthedoor.boltsfletching.ModItems;
import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.minecraft.client.Minecraft;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Environment(EnvType.CLIENT)
@Mixin(AbstractClientPlayer.class)
public abstract class AbstractClientPlayerMixin extends Player {

    public AbstractClientPlayerMixin(Level level, BlockPos pos, float yaw, GameProfile gameProfile) {
        super(level, pos, yaw, gameProfile);
    }

    // See this on how to override more bows: https://github.com/Globox1997/MedievalWeapons/blob/1.21/src/main/java/net/medievalweapons/mixin/client/AbstractClientPlayerEntityMixin.java
    @Inject(method = "getFieldOfViewModifier", at = @At(value = "TAIL"), locals = LocalCapture.CAPTURE_FAILSOFT, cancellable = true)
    private void getFovMultiplierMixin(CallbackInfoReturnable<Float> info, float f) {
        Item item = this.getUseItem().getItem();
        if (this.isUsingItem() && (item == ModItems.RECURVE_BOW || item == ModItems.LONG_BOW || item == ModItems.SHORT_BOW)) {
            int i = this.getTicksUsingItem();
            float g;
            g = (float) i / (float) ModItems.getBowStats(item).critTicks();
            if (g > 1.0F) {
                g = 1.0F;
            } else {
                g *= g;
            }
            f *= 1.0F - g * 0.15F;
            info.setReturnValue(Mth.lerp(Minecraft.getInstance().options.fovEffectScale().get().floatValue(), 1.0f, f));
        }

    }

}