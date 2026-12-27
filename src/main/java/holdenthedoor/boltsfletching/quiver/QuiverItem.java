package holdenthedoor.boltsfletching.quiver;

import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** A nine-stack, arrow-only container. */
public final class QuiverItem extends Item {
    public QuiverItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack quiver, ItemStack other, Slot slot, ClickAction action,
                                            Player player, SlotAccess access) {
        if (QuiverManager.isArrow(other) && QuiverManager.insertNextArrowStack(quiver, other)) {
            access.set(ItemStack.EMPTY);
            return true;
        }
        if (action == ClickAction.SECONDARY && other.isEmpty()) {
            ItemStack released = QuiverManager.removeNextArrowStack(quiver);
            if (!released.isEmpty()) {
                access.set(released);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack quiver, Slot slot, ClickAction action, Player player) {
        ItemStack slotStack = slot.getItem();
        if (QuiverManager.isArrow(slotStack) && QuiverManager.insertNextArrowStack(quiver, slotStack)) {
            slot.set(ItemStack.EMPTY);
            slot.setChanged();
            return true;
        }
        if (action == ClickAction.SECONDARY && slotStack.isEmpty()) {
            ItemStack released = QuiverManager.removeNextArrowStack(quiver);
            if (!released.isEmpty()) {
                slot.set(released);
                slot.setChanged();
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        int arrows = QuiverManager.getContents(stack).stream().mapToInt(ItemStack::getCount).sum();
        return Math.min(13, arrows * 13 / (QuiverManager.SLOT_COUNT * 64));
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return 0xA56A36;
    }
}
