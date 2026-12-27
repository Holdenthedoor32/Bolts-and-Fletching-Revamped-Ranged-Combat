package holdenthedoor.boltsfletching.mixin;

import net.minecraft.world.entity.ai.goal.RangedBowAttackGoal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RangedBowAttackGoal.class)
public interface RangedBowAttackGoalAccessor {
    @Mutable
    @Accessor("attackRadiusSqr")
    void setAttackRadiusSqr(float attackRadiusSqr);
}
