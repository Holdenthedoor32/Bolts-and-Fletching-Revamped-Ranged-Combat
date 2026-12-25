package holdenthedoor.boltsfletching.entity;

import holdenthedoor.boltsfletching.arrow.ArrowStats;
import holdenthedoor.boltsfletching.arrow.CustomArrowItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

public class CustomArrowEntity extends AbstractArrow {
    private static final EntityDataAccessor<ItemStack> DATA_ITEM_STACK =
            SynchedEntityData.defineId(CustomArrowEntity.class, EntityDataSerializers.ITEM_STACK);

    // 1. Required by EntityType.Builder when loading from NBT or spawning on client
    public CustomArrowEntity(EntityType<? extends CustomArrowEntity> entityType, Level level) {
        super(entityType, level);
    }

    // 2. Used by Dispensers (CustomArrowItem.asProjectile)
    public CustomArrowEntity(Level level, double x, double y, double z, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.CUSTOM_ARROW, x, y, z, level, pickupItemStack, firedFromWeapon);
        this.setSyncedItemStack(pickupItemStack);
        this.applyArrowStats(pickupItemStack);
    }

    // 3. Used by Bows & Crossbows (CustomArrowItem.createArrow)
    public CustomArrowEntity(Level level, LivingEntity owner, ItemStack pickupItemStack, @Nullable ItemStack firedFromWeapon) {
        super(ModEntities.CUSTOM_ARROW, owner, level, pickupItemStack, firedFromWeapon);
        this.setSyncedItemStack(pickupItemStack);
        this.applyArrowStats(pickupItemStack);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(DATA_ITEM_STACK, new ItemStack(Items.ARROW));
    }

    public void setSyncedItemStack(ItemStack stack) {
        this.entityData.set(DATA_ITEM_STACK, stack.copyWithCount(1));
    }

    // Called by your renderer in ModModelPredicates to fetch the texture
    public ItemStack getSyncedItemStack() {
        return this.entityData.get(DATA_ITEM_STACK);
    }

    private void applyArrowStats(ItemStack stack) {
        if (stack.getItem() instanceof CustomArrowItem customArrow) {
            ArrowStats stats = customArrow.getStats();
            this.setBaseDamage(stats.baseDamage());
        }
    }

    @Override
    public byte getPierceLevel() {
        byte basePierce = super.getPierceLevel();
        if (this.getSyncedItemStack().getItem() instanceof CustomArrowItem customArrow) {
            return (byte) Math.min(127, basePierce + customArrow.getStats().pierceLevel());
        }
        return basePierce;
    }

    @Override
    protected double getDefaultGravity() {
        if (this.getSyncedItemStack().getItem() instanceof CustomArrowItem customArrow) {
            return customArrow.getStats().gravity();
        }
        return super.getDefaultGravity();
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (this.getSyncedItemStack().getItem() instanceof CustomArrowItem customArrow) {
            ArrowStats stats = customArrow.getStats();
            if (stats.onHitEffect() != null) {
                stats.onHitEffect().accept(this, result);
            }
        }
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        ItemStack synced = this.getSyncedItemStack();
        return synced.isEmpty() ? new ItemStack(Items.ARROW) : synced.copyWithCount(1);
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        ItemStack synced = this.getSyncedItemStack();
        if (!synced.isEmpty()) {
            compound.put("CustomArrowItem", synced.save(this.registryAccess()));
        }
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("CustomArrowItem")) {
            ItemStack loaded = ItemStack.parseOptional(this.registryAccess(), compound.getCompound("CustomArrowItem"));
            this.setSyncedItemStack(loaded);
            this.applyArrowStats(loaded);
        }
    }
}
