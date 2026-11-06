package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.AlchemyProjectileAccess;
import net.minecraft.world.phys.HitResult;

public interface AlchemyProjectileState extends NativeCastCarrier {
    AlchemyBinding ironsNouveau$alchemy();
    void ironsNouveau$alchemy(AlchemyBinding binding);
    default void ironsNouveau$hit(HitResult hit) { ((AlchemyProjectileAccess)this).ironsNouveau$nativeHit(hit); }
    @Override default com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell confluxTrajectory() {
        var session=ironsNouveau$session();
        return session!=null&&session.execution() instanceof AlchemyTrajectory execution?execution.trajectory():null;
    }
}
