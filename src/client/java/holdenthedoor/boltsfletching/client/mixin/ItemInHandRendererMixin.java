package holdenthedoor.boltsfletching.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import holdenthedoor.boltsfletching.ModItems;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Environment(EnvType.CLIENT)
@Mixin(ItemInHandRenderer.class)
public class ItemInHandRendererMixin {

    @Unique
    private boolean hasPlayedCritSound = false;

    @Inject(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/ItemInHandRenderer;" +
                            "renderItem(Lnet/minecraft/world/entity/LivingEntity;" +
                            "Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/" +
                            "world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;" +
                            "Lnet/minecraft/client/renderer/MultiBufferSource;I)V"
            )
    )
    private void applyBowShake(
            AbstractClientPlayer player,
            float partialTicks,
            float pitch,
            InteractionHand hand,
            float swingProgress,
            ItemStack stack,
            float equippedProgress,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int combinedLight,
            CallbackInfo ci
    ) {
        if (!player.isUsingItem() || player.getUseItem() != stack) {
            if (!player.isUsingItem()) {
                this.hasPlayedCritSound = false;
            }
            return;
        }

        Item item = stack.getItem();
        int thresholdTicks = ModItems.getBowStats(item).shakeThreshold();
        int critTicks = ModItems.getBowStats(item).critTicks();
        float heldTicks = player.getTicksUsingItem() + partialTicks;

        if (item instanceof BowItem && critTicks > 0 && heldTicks >= critTicks && !this.hasPlayedCritSound) {
            player.playSound(SoundEvents.ARROW_HIT_PLAYER, 0.5F, 1.0F);
            this.hasPlayedCritSound = true;
        }

        if (thresholdTicks > 0) {
            if (heldTicks > thresholdTicks) {
                float overdrawTicks = heldTicks - thresholdTicks;
                float intensity = Mth.clamp(overdrawTicks / 60.0F, 0.0F, 1.0F);

                float shakeX = Mth.sin(heldTicks * 1.7F) * 0.02F * intensity;
                float shakeY = Mth.cos(heldTicks * 2.3F) * 0.02F * intensity;
                float rollDegrees = Mth.sin(heldTicks * 1.3F) * 2.5F * intensity;

                poseStack.translate(shakeX, shakeY, 0.0F);
                poseStack.mulPose(Axis.ZP.rotationDegrees(rollDegrees));
            }
        }
    }

    @ModifyConstant(
            method = "renderArmWithItem",
            constant = @Constant(floatValue = 20.0F)
    )
    private float syncBowHandPullbackSpeed(
            float originalCritTicks,
            @Local(argsOnly = true) AbstractClientPlayer player,
            @Local(argsOnly = true) ItemStack stack
    ) {
        if (player.isUsingItem() && player.getUseItem() == stack && stack.getItem() instanceof BowItem) {
            return (float) ModItems.getBowStats(stack.getItem()).critTicks();
        }
        return originalCritTicks;
    }

    @Redirect(
            method = "renderArmWithItem",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z"
            )
    )
    private boolean boltsfletching$CustomCrossbowFirstPerson(ItemStack stack, Item item) {
        if (item == Items.CROSSBOW && stack.getItem() instanceof CrossbowItem) {
            return true;
        }
        return stack.is(item);
    }


}
