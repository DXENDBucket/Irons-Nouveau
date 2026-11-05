package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.ServantGazeSupport;
import jp.aquafactory.apprenticecodex.spell.servantgaze.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.servantgaze.ServantGazeManager",remap=false)
public abstract class ApprenticeServantManagerMixin {
    @Inject(method="validate",at=@At("HEAD"),cancellable=true,remap=false)
    private static void ironsNouveau$lease(ServantGazeStaffEntity staff,CallbackInfoReturnable<ServantGazeManager.ValidationResult> cir){
        if(!ServantGazeSupport.managed(staff))return;
        var owner=staff.getOwner();
        cir.setReturnValue(owner==null || !owner.isAlive() || owner.level()!=staff.level()?ServantGazeManager.ValidationResult.INVALID:
            staff.level().getGameTime()>=((ApprenticeServantStaffAccess)staff).ironsNouveau$expiry()?ServantGazeManager.ValidationResult.EXPIRED:ServantGazeManager.ValidationResult.ACTIVE);
    }
}
