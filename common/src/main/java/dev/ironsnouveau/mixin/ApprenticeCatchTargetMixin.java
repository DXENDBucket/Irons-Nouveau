package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.catchflame.CatchFlame",remap=false)
public abstract class ApprenticeCatchTargetMixin {
 @Inject(method="resolveCastTarget",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$target(Level world,LivingEntity caster,CallbackInfoReturnable<Object> cir){
  var hit=dev.ironsnouveau.compat.apprentice.CatchFlameAdapter.target();
  if(hit!=null)cir.setReturnValue(dev.ironsnouveau.compat.apprentice.CatchFlameAdapter.nativeTarget(hit));
 }
}
