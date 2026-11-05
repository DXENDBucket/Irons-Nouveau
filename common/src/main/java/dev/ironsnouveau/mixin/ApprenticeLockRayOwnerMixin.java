package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.ApprenticeChannelScope;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.lockonray.LockOnRayLaserEntity",remap=false)
public abstract class ApprenticeLockRayOwnerMixin {
 @Unique private LivingEntity ironsNouveau$emitter;
 @WrapMethod(method="launch",remap=false)
 private void ironsNouveau$owner(LivingEntity owner,Vec3 origin,Entity target,float damage,Operation<Void> original){
  var f=ApprenticeChannelScope.current();
  ironsNouveau$emitter=f!=null&&f.ray()&&!f.atPosition()?f.actor():null;
  original.call(f!=null&&f.ray()?f.resolution().damageOwner():owner,origin,target,damage);
 }
 // The native owner is damage credit; an allied physical emitter must not collide with its own shot.
 @WrapMethod(method={"canHitEntity","m_5603_"},remap=false)
 private boolean ironsNouveau$excludeEmitter(Entity target,Operation<Boolean> original){return target!=ironsNouveau$emitter&&original.call(target);}
}
