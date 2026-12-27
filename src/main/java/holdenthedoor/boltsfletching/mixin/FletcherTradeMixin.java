package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.ModItems;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Villager.class)
public abstract class FletcherTradeMixin {

    @Inject(method = "updateTrades", at = @At("TAIL"))
    private void replaceCrossbowTrades(CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        MerchantOffers offers = self.getOffers();

        for (int i = 0; i < offers.size(); i++) {
            MerchantOffer offer = offers.get(i);
            ItemStack result = offer.getResult();

            if (result.is(Items.CROSSBOW)) {
                float roll = self.getRandom().nextFloat();
                Item replacementCrossbow = roll < 0.85F ? ModItems.HUNTING_CROSSBOW
                        : ModItems.ARBALEST_CROSSBOW;
                ItemStack replaced = result.transmuteCopy(replacementCrossbow);
                offers.set(i, new MerchantOffer(
                        offer.getItemCostA(),
                        offer.getItemCostB(),
                        replaced,
                        offer.getUses(),
                        offer.getMaxUses(),
                        offer.getXp(),
                        offer.getPriceMultiplier(),
                        offer.getDemand()
                ));
            } else if (result.is(Items.BOW)) {
            float roll = self.getRandom().nextFloat();
            Item replacementBow = roll < 0.40F ? ModItems.RECURVE_BOW : (roll < 0.80F ? ModItems.SHORT_BOW : ModItems.LONG_BOW);
            ItemStack replaced = result.transmuteCopy(replacementBow);
            offers.set(i, new MerchantOffer(
                    offer.getItemCostA(),
                    offer.getItemCostB(),
                    replaced,
                    offer.getUses(),
                    offer.getMaxUses(),
                    offer.getXp(),
                    offer.getPriceMultiplier(),
                    offer.getDemand()
            ));
        }

    }
    }
}
