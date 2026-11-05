package dev.ironsnouveau.mixin;
import dev.ironsnouveau.casting.EffectResources;
import jp.aquafactory.apprenticecodex.spell.archermultiple.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.archermultiple.ArcherMultipleManager",remap=false)
public abstract class ApprenticeArcherManagerMixin {
 @Inject(method="validate",at=@At("HEAD"),cancellable=true,remap=false)
 private static void ironsNouveau$lease(ArcherMultipleBowEntity bow,CallbackInfoReturnable<ArcherMultipleManager.ValidationResult> cir){
  if(!EffectResources.managed(bow))return;var owner=bow.getOwner();
  cir.setReturnValue(owner==null||!owner.isAlive()||owner.level()!=bow.level()?ArcherMultipleManager.ValidationResult.INVALID:
    bow.level().getGameTime()>=((ApprenticeArcherBowAccess)bow).ironsNouveau$expiry()?ArcherMultipleManager.ValidationResult.EXPIRED:ArcherMultipleManager.ValidationResult.ACTIVE);
 }
}
