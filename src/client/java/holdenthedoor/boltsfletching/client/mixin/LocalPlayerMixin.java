package holdenthedoor.boltsfletching.client.mixin;

import holdenthedoor.boltsfletching.ModItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Environment(EnvType.CLIENT)
@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin extends AbstractClientPlayer {
    public LocalPlayerMixin() { super(null, null); }

    @ModifyConstant(method = "aiStep", constant = @Constant(floatValue = 0.2F))
    private float customBowMovementSpeed(float originalSlowdown) {
        if (this.isUsingItem()) {
            Item usedItem = this.getUseItem().getItem();
            if (usedItem instanceof BowItem) {
                return ModItems.getBowStats(usedItem).drawSpeedMultiplier();
            }
            if (usedItem instanceof CrossbowItem) {
                return ModItems.getCrossbowStats(usedItem).drawSpeedMultiplier();
            }
        }
        return originalSlowdown;
    }
}
