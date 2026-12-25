package holdenthedoor.boltsfletching.arrow;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.function.BiConsumer;

public record ArrowStats(
        double baseDamage,
        float gravity,
        byte pierceLevel,
        ResourceLocation texture,
        @Nullable BiConsumer<AbstractArrow, HitResult> onHitEffect
) {
    public static ArrowStats of(double baseDamage, ResourceLocation texture) {
        return new ArrowStats(baseDamage, 0.05F, (byte) 0, texture, null);
    }
}
