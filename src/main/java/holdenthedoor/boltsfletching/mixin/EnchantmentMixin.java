package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.arrow.ArrowRecovery;
import net.minecraft.core.Holder;
import net.minecraft.util.random.Weight;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.item.enchantment.Enchantments;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;
import java.util.stream.Stream;

@Mixin(EnchantmentHelper.class)
public class EnchantmentMixin {

    @Inject(method = "getAvailableEnchantmentResults", at = @At("RETURN"))
    private static void adjustEnchantmentWeights(
            int level,
            ItemStack stack,
            Stream<Holder<Enchantment>> possibleEnchantments,
            CallbackInfoReturnable<List<EnchantmentInstance>> cir
    ) {
        List<EnchantmentInstance> results = cir.getReturnValue();
        boolean isCrossbow = stack.getItem() instanceof CrossbowItem;

        for (int i = 0; i < results.size(); i++) {
            EnchantmentInstance original = results.get(i);
            int customWeight = -1;

            if (isCrossbow && original.enchantment.is(ArrowRecovery.SCAVENGER_ENCHANTMENT)) {
                customWeight = 3; // Rarer on crossbows (3 vs 8 on bows)
            } else if (original.enchantment.is(Enchantments.MULTISHOT)) {
                customWeight = 4; // Buffed from vanilla 2 -> 5
            } else if (original.enchantment.is(Enchantments.PUNCH)) {
                customWeight = 4; // Buffed from vanilla 2 -> 5
            }

            if (customWeight > 0) {
                final int finalWeight = customWeight;
                results.set(i, new EnchantmentInstance(original.enchantment, original.level) {
                    @Override
                    public @NotNull Weight getWeight() {
                        return Weight.of(finalWeight);
                    }
                });
            }
        }
    }
}
