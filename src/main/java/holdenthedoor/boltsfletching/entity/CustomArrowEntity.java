package holdenthedoor.boltsfletching.entity;

import holdenthedoor.boltsfletching.ModItems;
import holdenthedoor.boltsfletching.arrow.ArrowRecovery;
import holdenthedoor.boltsfletching.arrow.ArrowStats;
import holdenthedoor.boltsfletching.arrow.CustomArrowItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

import static java.util.Objects.requireNonNullElse;

public class CustomArrowEntity extends AbstractArrow {

    public static final ResourceKey<DamageType> BODKIN_ARROW_DAMAGE =
            ResourceKey.create(Registries.DAMAGE_TYPE, ResourceLocation.fromNamespaceAndPath("bolts-and-fletching", "bodkin_arrow"));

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
    protected void onHitEntity(EntityHitResult result) {
        Item arrowItem = this.getSyncedItemStack().getItem();
        Entity target = result.getEntity();

        boolean isSwallowtail = arrowItem == ModItems.IRON_SWALLOWTAIL_ARROW
                || arrowItem == ModItems.DIAMOND_SWALLOWTAIL_ARROW
                || arrowItem == ModItems.NETHERITE_SWALLOWTAIL_ARROW;
        boolean isBodkin = arrowItem == ModItems.IRON_BODKIN_ARROW
                || arrowItem == ModItems.DIAMOND_BODKIN_ARROW
                || arrowItem == ModItems.NETHERITE_BODKIN_ARROW;
        boolean isBroadhead = arrowItem == ModItems.IRON_BROAD_ARROW
                || arrowItem == ModItems.DIAMOND_BROAD_ARROW
                || arrowItem == ModItems.NETHERITE_BROAD_ARROW;

        // 1. Bodkin Arrow: Bypasses armor using your custom DamageType
        if (isBodkin) {
            boolean blockedByShield = target instanceof LivingEntity living && living.isBlocking();
            double speed = this.getDeltaMovement().length();
            float damage = (float) Mth.clamp(speed * this.getBaseDamage(), 0.0, Integer.MAX_VALUE);
            if (this.isCritArrow()) {
                damage += this.random.nextInt((int) (damage / 2.0F + 2.0F));
            }

            Entity shooter = this.getOwner();
            DamageSource bodkinSource = new DamageSource(
                    this.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE).getHolderOrThrow(BODKIN_ARROW_DAMAGE),
                    this,
                    shooter != null ? shooter : this
            );

            if (!blockedByShield && target.hurt(bodkinSource, damage)) {
                if (target instanceof LivingEntity livingTarget) {
                    ArrowRecovery.tryStoreArrowOnHit(livingTarget, this, this.getSyncedItemStack());
                }
                if (target instanceof LivingEntity livingTarget) {
                    if (!this.level().isClientSide) {
                        livingTarget.setArrowCount(livingTarget.getArrowCount() + 1);
                    }
                    this.doPostHurtEffects(livingTarget);
                }
                this.playSound(this.getDefaultHitGroundSoundEvent(), 1.0F, 1.2F / (this.random.nextFloat() * 0.2F + 0.9F));
                if (this.getPierceLevel() <= 0) {
                    this.discard();
                }
            } else {
                // Disables shields
                this.tryDisableTargetShield(target);

                this.setDeltaMovement(this.getDeltaMovement().scale(-0.1));
                this.setYRot(this.getYRot() + 180.0F);
                this.yRotO += 180.0F;
                if (!this.level().isClientSide && this.getDeltaMovement().lengthSqr() < 1.0E-7) {
                    if (this.pickup == AbstractArrow.Pickup.ALLOWED) {
                        this.spawnAtLocation(this.getPickupItem(), 0.1F);
                    }
                    this.discard();
                }
            }
            return;
        }

        // 2. Swallowtail Arrow( +6 flat damage against Animals and WaterAnimals) & Broadhead (+2 vs Unarmored Mobs)
        double originalBaseDamage = this.getBaseDamage();
        double bonusDamage = 0.0;
        if (isSwallowtail && (target instanceof Animal || target instanceof WaterAnimal)) {
            bonusDamage = 5.0;
        } else if (isBroadhead && target instanceof LivingEntity livingTarget && livingTarget.getArmorValue() <= 0) {
            bonusDamage = 2.0;
        }
        if (bonusDamage > 0.0) {
            double speed = this.getDeltaMovement().length();
            if (speed > 0.0) {
                this.setBaseDamage(originalBaseDamage + (bonusDamage/speed));
            }
        }
        super.onHitEntity(result);
        this.setBaseDamage(originalBaseDamage);
        this.tryDisableTargetShield(target);

        if (target instanceof LivingEntity livingTarget && (this.isRemoved() || this.getPierceLevel() > 0)) {
            ArrowRecovery.tryStoreArrowOnHit(livingTarget, this, this.getSyncedItemStack());
        }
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
    protected @NotNull ItemStack getDefaultPickupItem() {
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

    private void tryDisableTargetShield(Entity target) {
        ItemStack weapon = requireNonNullElse(this.getWeaponItem(), ItemStack.EMPTY);
        if (!weapon.is(ModItems.ARBALEST_CROSSBOW)) {
            return;
        }

        if (target instanceof LivingEntity livingTarget && livingTarget.isBlocking()) {
            if (!this.level().isClientSide) {
                if (livingTarget instanceof Player playerTarget) {
                    playerTarget.disableShield();
                } else {
                    livingTarget.stopUsingItem();
                    this.level().broadcastEntityEvent(livingTarget, (byte) 30);
                }
            }
        }
    }
}
