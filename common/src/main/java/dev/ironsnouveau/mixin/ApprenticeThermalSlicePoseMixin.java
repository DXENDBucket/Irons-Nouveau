package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.thermalslice.ThermalSliceKatanaEntity",remap=false)
public abstract class ApprenticeThermalSlicePoseMixin implements AnchoredWeaponState {
 @Unique private ExecutionAnchor ironsNouveau$anchor;
 public ExecutionAnchor ironsNouveau$anchor(){return ironsNouveau$anchor;}
 public void ironsNouveau$anchor(ExecutionAnchor value){ironsNouveau$anchor=value;}
 @Inject(method="refreshAttackPose",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$pose(LivingEntity owner,CallbackInfo ci){
  if(ironsNouveau$anchor==null)return;
  var pose=ironsNouveau$anchor.sample();var e=(Entity)(Object)this;
  var flat=new net.minecraft.world.phys.Vec3(pose.direction().x,0,pose.direction().z);
  if(flat.lengthSqr()<1e-8)flat=net.minecraft.world.phys.Vec3.directionFromRotation(0,owner.getYHeadRot());flat=flat.normalize();
  var base=ironsNouveau$anchor.entity()==null?pose.origin():pose.origin().add(0,-.75,0);
  ApprenticeAnchors.place(e,base,flat);if(ironsNouveau$anchor.entity()!=null)e.move(net.minecraft.world.entity.MoverType.SELF,flat.scale(.2));ci.cancel();
 }
}
