package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import jp.aquafactory.apprenticecodex.spell.fieldoverseer.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.fieldoverseer.FieldOverseerManager",remap=false)
public abstract class ApprenticeFieldManagerMixin {
 @Inject(method="validate",at=@At("HEAD"),cancellable=true,remap=false)
 private static void ironsNouveau$lease(FieldOverseerStaffEntity staff,CallbackInfoReturnable<FieldOverseerManager.ValidationResult> cir){
  if(!FieldOverseerSupport.managed(staff))return;
  var owner=staff.getSummoner();
  cir.setReturnValue(owner==null||!owner.isAlive()||owner.level()!=staff.level()?FieldOverseerManager.ValidationResult.INVALID:
   staff.level().getGameTime()>=((FieldStaffState)staff).ironsNouveau$expiry()?FieldOverseerManager.ValidationResult.EXPIRED:FieldOverseerManager.ValidationResult.ACTIVE);
 }
}
