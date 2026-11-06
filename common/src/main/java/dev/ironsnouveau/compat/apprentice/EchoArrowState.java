package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.casting.*;
import net.minecraft.world.phys.HitResult;

/** Optional native entity attachment; it does not load native classes in vanilla hooks. */
public interface EchoArrowState extends NativeCastCarrier {
    default void ironsNouveau$hit(HitResult hit) { ((dev.ironsnouveau.mixin.AlchemyProjectileAccess) this).ironsNouveau$nativeHit(hit); }
    @Override default com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell confluxTrajectory() {
        var session = ironsNouveau$session();
        return ironsNouveau$arsDriven() && session != null && session.execution() instanceof EchoArrowExecution execution
                ? execution.trajectory() : null;
    }
}
