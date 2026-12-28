package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.ModItems;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.item.trading.MerchantOffers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Villager.class)
public abstract class FletcherTradeMixin {

    @Inject(method = "updateTrades", at = @At("TAIL"))
    private void customizeFletcherTrades(CallbackInfo ci) {
        Villager self = (Villager) (Object) this;
        if (self.getVillagerData().getProfession() != VillagerProfession.FLETCHER) {
            return;
        }

        RandomSource random = self.getRandom();
        MerchantOffers offers = self.getOffers();

        for (int i = 0; i < offers.size(); i++) {
            MerchantOffer offer = offers.get(i);
            ItemStack costA = offer.getBaseCostA();
            ItemStack result = offer.getResult();

            // 1. Apprentice (Level 2): 26 Flint -> 1 Emerald  ==>  14 Flint Arrowheads -> 1 Emerald
            if (costA.is(Items.FLINT) && result.is(Items.EMERALD)) {
                offers.set(i, new MerchantOffer(
                        new ItemCost(ModItems.FLINT_ARROWHEAD, 14),
                        Optional.empty(),
                        new ItemStack(Items.EMERALD, 1),
                        offer.getUses(),
                        offer.getMaxUses(),
                        offer.getXp(),
                        offer.getPriceMultiplier(),
                        offer.getDemand()
                ));
            }

            // 2. Journeyman (Level 3): 14 String -> 1 Emerald  ==>  3 Random Iron Arrowheads -> 1 Emerald
            else if (costA.is(Items.STRING) && result.is(Items.EMERALD)) {
                Item[] ironArrowheads = {
                        ModItems.IRON_BROAD_ARROWHEAD,
                        ModItems.IRON_BODKIN_ARROWHEAD,
                        ModItems.IRON_SWALLOWTAIL_ARROWHEAD
                };
                Item chosenHead = ironArrowheads[random.nextInt(ironArrowheads.length)];
                offers.set(i, new MerchantOffer(
                        new ItemCost(chosenHead, 3),
                        Optional.empty(),
                        new ItemStack(Items.EMERALD, 1),
                        offer.getUses(),
                        offer.getMaxUses(),
                        offer.getXp(),
                        offer.getPriceMultiplier(),
                        offer.getDemand()
                ));
            }

            // 3. Bow Trades: 2 Emeralds -> Unenchanted Bow (5 Emeralds) | 7-21 Emeralds -> Enchanted Bow
            else if (result.is(Items.BOW)) {
                float roll = random.nextFloat();
                Item replacementBow = roll < 0.40F ? ModItems.RECURVE_BOW
                        : (roll < 0.80F ? ModItems.SHORT_BOW : ModItems.LONG_BOW);
                ItemStack replacedBow = result.transmuteCopy(replacementBow);

                ItemCost newCostA = !replacedBow.isEnchanted()
                        ? new ItemCost(Items.EMERALD, 5)
                        : offer.getItemCostA();

                offers.set(i, new MerchantOffer(
                        newCostA,
                        offer.getItemCostB(),
                        replacedBow,
                        offer.getUses(),
                        offer.getMaxUses(),
                        offer.getXp(),
                        offer.getPriceMultiplier(),
                        offer.getDemand()
                ));
            }

            // 4. Crossbow Trades: 3 Emeralds -> Hunter's (4 Emeralds) | 8-22 Emeralds -> Enchanted Arbalest (12-25 Emeralds)
            else if (result.is(Items.CROSSBOW)) {
                if (!result.isEnchanted()) {
                    offers.set(i, new MerchantOffer(
                            new ItemCost(Items.EMERALD, 4),
                            Optional.empty(),
                            result.transmuteCopy(ModItems.HUNTING_CROSSBOW),
                            offer.getUses(),
                            offer.getMaxUses(),
                            offer.getXp(),
                            offer.getPriceMultiplier(),
                            offer.getDemand()
                    ));
                } else {
                    // Preserves the vanilla random enchantments on the Arbalest and shifts price to 12-25 Emeralds
                    int newPrice = Math.clamp(offer.getBaseCostA().getCount() +4, 12, 48);
                            offers.set(i, new MerchantOffer(
                            new ItemCost(Items.EMERALD, newPrice),
                            Optional.empty(),
                            result.transmuteCopy(ModItems.ARBALEST_CROSSBOW),
                            offer.getUses(),
                            offer.getMaxUses(),
                            offer.getXp(),
                            offer.getPriceMultiplier(),
                            offer.getDemand()
                    ));
                }
            }

            // 5. Master (Level 5): 2 Emeralds + 5 Arrows -> 5 Tipped Arrows  ==>  4 Emeralds -> 8 Iron Arrows (20% Broad / 40% Bodkin / 40% Swallowtail)
            else if (result.is(Items.TIPPED_ARROW)) {
                float roll = random.nextFloat();
                Item chosenArrow = roll < 0.20F ? ModItems.DIAMOND_BROAD_ARROW
                        : (roll < 0.60F ? ModItems.DIAMOND_BODKIN_ARROW : ModItems.DIAMOND_SWALLOWTAIL_ARROW);

                offers.set(i, new MerchantOffer(
                        new ItemCost(Items.EMERALD, 4),
                        Optional.empty(),
                        new ItemStack(chosenArrow, 8),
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
