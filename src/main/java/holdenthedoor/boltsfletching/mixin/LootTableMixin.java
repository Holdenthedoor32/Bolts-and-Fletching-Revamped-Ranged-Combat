package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.ModItems;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.storage.loot.LootTable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;

@Mixin(LootTable.class)
public class LootTableMixin {

    @ModifyVariable(
            method = "getRandomItemsRaw(Lnet/minecraft/world/level/storage/loot/LootContext;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            argsOnly = true
    )
    private Consumer<ItemStack> replaceVanillaWeaponDrops(Consumer<ItemStack> originalConsumer) {
        return stack -> {
            if (stack.is(Items.CROSSBOW)) {
                float roll = ThreadLocalRandom.current().nextFloat();
                Item replacementCrossbow = roll < 0.95F ? ModItems.HUNTING_CROSSBOW
                        : ModItems.ARBALEST_CROSSBOW;
                originalConsumer.accept(stack.transmuteCopy(replacementCrossbow));
            } else if (stack.is(Items.BOW)) {
                float roll = ThreadLocalRandom.current().nextFloat();
                Item replacementBow = roll < 0.40F ? ModItems.RECURVE_BOW
                        : (roll < 0.80F ? ModItems.SHORT_BOW : ModItems.LONG_BOW);
                originalConsumer.accept(stack.transmuteCopy(replacementBow));
            } else {
                originalConsumer.accept(stack);
            }
        };
    }
}
