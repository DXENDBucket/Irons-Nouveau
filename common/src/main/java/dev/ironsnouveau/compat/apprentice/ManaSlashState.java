package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.casting.NativeCastCarrier;
import net.minecraft.world.phys.HitResult;
public interface ManaSlashState extends NativeCastCarrier {
 void ironsNouveau$hit(HitResult hit);
 default com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell confluxTrajectory(){var s=ironsNouveau$session();return s!=null&&s.execution() instanceof ManaSlashExecution e?e.trajectory():null;}
}
