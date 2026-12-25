package holdenthedoor.boltsfletching.arrow;

import holdenthedoor.boltsfletching.ModItems;
import holdenthedoor.boltsfletching.entity.CustomArrowEntity;
import net.minecraft.core.Direction;
import net.minecraft.core.Position;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ArrowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class CustomArrowItem extends ArrowItem {
    private final ArrowStats stats;

    public CustomArrowItem(Properties properties, ArrowStats stats) {
        super(properties);
        this.stats = stats;
    }

    public ArrowStats getStats() {
        return this.stats;
    }

    private double getArrowBaseDamage() {
        // If ArrowStats already has a damage field (e.g., this.stats.damage()), return that instead!
        if (this == ModItems.IRON_BROAD_ARROW
                || this == ModItems.IRON_BODKIN_ARROW
                || this == ModItems.IRON_SWALLOWTAIL_ARROW) {
            return 3.0;
        } else if (this == ModItems.DIAMOND_BROAD_ARROW
                || this == ModItems.DIAMOND_BODKIN_ARROW
                || this == ModItems.DIAMOND_SWALLOWTAIL_ARROW) {
            return 5.0;
        }
        return 1.0; // Default fallback
    }

    @Override
    public @NotNull AbstractArrow createArrow(Level level, ItemStack ammo, LivingEntity shooter, @Nullable ItemStack weapon) {
        CustomArrowEntity arrow = new CustomArrowEntity(level, shooter, ammo.copyWithCount(1), weapon);
        arrow.setBaseDamage(getArrowBaseDamage());
        return arrow;
    }

    @Override
    public @NotNull Projectile asProjectile(Level level, Position pos, ItemStack stack, Direction direction) {
        CustomArrowEntity arrow = new CustomArrowEntity(level, pos.x(), pos.y(), pos.z(), stack.copyWithCount(1), null);
        arrow.setBaseDamage(getArrowBaseDamage());
        arrow.pickup = AbstractArrow.Pickup.ALLOWED;
        return arrow;
    }
}
