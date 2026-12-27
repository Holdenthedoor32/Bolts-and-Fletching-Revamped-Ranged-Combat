package holdenthedoor.boltsfletching.entity;

import net.minecraft.world.item.ItemStack;
import java.util.List;

public interface StuckArrowHolder {
    void boltsfletching$addStuckArrow(ItemStack stack);
    List<ItemStack> boltsfletching$getStuckArrows();
    void boltsfletching$clearStuckArrows();
}
