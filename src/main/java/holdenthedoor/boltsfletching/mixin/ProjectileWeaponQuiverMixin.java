package holdenthedoor.boltsfletching.mixin;

import holdenthedoor.boltsfletching.quiver.QuiverManager;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ProjectileWeaponItem.class)
public abstract class ProjectileWeaponQuiverMixin {

    @Inject(method = "createProjectile", at = @At("RETURN"))
    private void boltsfletching$consumeQuiverArrow(
            Level level,
            LivingEntity shooter,
            ItemStack weaponStack,
            ItemStack projectileStack,
            boolean isCrit,
            CallbackInfoReturnable<Projectile> cir
    ) {
        if (level.isClientSide || !(shooter instanceof Player player)) {
            return;
        }

        boolean isFreeAmmo = player.isCreative()
                || projectileStack.has(DataComponents.INTANGIBLE_PROJECTILE);

        if (!isFreeAmmo && QuiverManager.isSelectedArrow(player, projectileStack)) {
            // The selected quiver stack is a copy, so we decrement the quiver's stored component directly.
            QuiverManager.consumeArrow(player, projectileStack, 1);
        }
    }
}
