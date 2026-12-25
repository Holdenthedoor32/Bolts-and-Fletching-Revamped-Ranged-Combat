package holdenthedoor.boltsfletching.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import holdenthedoor.boltsfletching.ModItems;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(BowItem.class)
public class BowMixin {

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
        int thresholdTicks = ModItems.getShakeThreshold(stack.getItem());
        if (thresholdTicks > 0) {
            int heldTicks = stack.getUseDuration(entity) - timeLeft;
            if (heldTicks > thresholdTicks) {
                float overdrawTicks = heldTicks - thresholdTicks;
                float intensity = Mth.clamp(overdrawTicks / 60.0F, 0.0F, 1.0F);
                return originalInaccuracy + (intensity * 10.0F);
            }
        }
        return originalInaccuracy;
    }
}

