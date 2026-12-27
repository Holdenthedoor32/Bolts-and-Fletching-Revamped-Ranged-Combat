package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.entity.StuckArrowHolder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity implements StuckArrowHolder {

    @Unique
    private final List<ItemStack> stuckArrows = new ArrayList<>();

    protected LivingEntityMixin(EntityType<?> entityType, Level level) {
        super(entityType, level);
    }

    @Override
    public void boltsfletching$addStuckArrow(ItemStack stack) {
        if (!stack.isEmpty()) {
            this.stuckArrows.add(stack.copyWithCount(1));
        }
    }

    @Override
    public List<ItemStack> boltsfletching$getStuckArrows() {
        return this.stuckArrows;
    }

    @Override
    public void boltsfletching$clearStuckArrows() {
        this.stuckArrows.clear();
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void saveStuckArrows(CompoundTag compound, CallbackInfo ci) {
        if (!this.stuckArrows.isEmpty()) {
            ListTag list = new ListTag();
            HolderLookup.Provider registries = this.registryAccess();
            for (ItemStack stack : this.stuckArrows) {
                if (!stack.isEmpty()) {
                    list.add(stack.save(registries));
                }
            }
            compound.put("BoltsFletchingStuckArrows", list);
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void loadStuckArrows(CompoundTag compound, CallbackInfo ci) {
        this.stuckArrows.clear();
        if (compound.contains("BoltsFletchingStuckArrows", Tag.TAG_LIST)) {
            ListTag list = compound.getList("BoltsFletchingStuckArrows", Tag.TAG_COMPOUND);
            HolderLookup.Provider registries = this.registryAccess();
            for (int i = 0; i < list.size(); i++) {
                ItemStack loaded = ItemStack.parseOptional(registries, list.getCompound(i));
                if (!loaded.isEmpty()) {
                    this.stuckArrows.add(loaded);
                }
            }
        }
    }
}
