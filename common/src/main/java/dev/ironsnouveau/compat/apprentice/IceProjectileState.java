package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.casting.NativeCastCarrier;
import net.minecraft.world.phys.HitResult;
public interface IceProjectileState extends NativeCastCarrier {
    void ironsNouveau$hit(HitResult hit);
    default com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell confluxTrajectory(){
        var session=ironsNouveau$session();return session!=null&&session.execution() instanceof IceProjectileExecution flight?flight.trajectory():null;
    }
}
