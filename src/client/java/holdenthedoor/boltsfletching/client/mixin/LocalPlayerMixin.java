package holdenthedoor.boltsfletching.client.mixin;

import holdenthedoor.boltsfletching.ModItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BowItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Environment(EnvType.CLIENT)
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends AbstractClientPlayer {
    public LocalPlayerMixin() { super(null, null); }

    @ModifyConstant(method = "aiStep", constant = @Constant(floatValue = 0.2F))
    private float customBowMovementSpeed(float originalSlowdown) {
        if (this.isUsingItem() && this.getUseItem().getItem() instanceof BowItem) {
            return ModItems.getBowStats(this.getUseItem().getItem()).drawSpeedMultiplier();
        }
        return originalSlowdown;
    }
}