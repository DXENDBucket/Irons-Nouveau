package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.servantgaze.ServantGazeStaffEntity",remap=false)
public interface ApprenticeServantStaffAccess {
    @Accessor("expirationGameTime") long ironsNouveau$expiry();
    @Invoker("discardForLifecycle") void ironsNouveau$discard();
}
