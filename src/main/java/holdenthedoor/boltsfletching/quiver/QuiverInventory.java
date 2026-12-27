package holdenthedoor.boltsfletching.quiver;

import net.minecraft.core.NonNullList;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/** Menu inventory backed by a quiver ItemStack's container component. */
public final class QuiverInventory implements Container {
    private final Player owner;
    private final ItemStack quiver;
    private final NonNullList<ItemStack> contents;

    public QuiverInventory(Player owner, ItemStack quiver) {
        this.owner = owner;
        this.quiver = quiver;
        this.contents = NonNullList.withSize(QuiverManager.SLOT_COUNT, ItemStack.EMPTY);
        List<ItemStack> savedContents = QuiverManager.getContents(quiver);
        for (int slot = 0; slot < QuiverManager.SLOT_COUNT; slot++) {
            this.contents.set(slot, savedContents.get(slot));
        }
    }

    @Override
    public int getContainerSize() {
        return QuiverManager.SLOT_COUNT;
    }

    @Override
    public boolean isEmpty() {
        return this.contents.stream().allMatch(ItemStack::isEmpty);
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return this.contents.get(slot);
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack result = this.contents.get(slot).split(amount);
        if (!result.isEmpty()) {
            this.setChanged();
        }
        return result;
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = this.contents.set(slot, ItemStack.EMPTY);
        if (!result.isEmpty()) {
            this.setChanged();
        }
        return result;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        this.contents.set(slot, stack);
        this.setChanged();
    }

    @Override
    public void setChanged() {
        QuiverManager.setContents(this.quiver, this.contents);
    }

    @Override
    public boolean stillValid(Player player) {
        return player == this.owner && !this.quiver.isEmpty();
    }

    @Override
    public void clearContent() {
        this.contents.clear();
        for (int slot = 0; slot < QuiverManager.SLOT_COUNT; slot++) {
            this.contents.add(ItemStack.EMPTY);
        }
        this.setChanged();
    }

    public ItemStack getQuiver() {
        return this.quiver;
    }
}
