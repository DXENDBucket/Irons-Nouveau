package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.GunBinding;
import jp.aquafactory.apprenticecodex.utility.RaycastTools;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.ClipContext;
import java.util.function.Predicate;
import org.spongepowered.asm.mixin.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.utility.RaycastTools",remap=false)
public abstract class ApprenticeGunRaycastMixin {
 @WrapMethod(method="raycast(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;DDDLnet/minecraft/world/level/ClipContext$Block;Ljava/util/function/Predicate;)Ljp/aquafactory/apprenticecodex/utility/RaycastTools$TargetResult;",remap=false)
 private static RaycastTools.TargetResult ironsNouveau$ray(Entity source,Vec3 look,double blocks,double entities,double width,ClipContext.Block shape,Predicate<Entity> predicate,Operation<RaycastTools.TargetResult> original){
  var b=GunBinding.current();if(b==null){
   var m=dev.ironsnouveau.compat.apprentice.MachineBinding.current();
   return m==null?original.call(source,look,blocks,entities,width,shape,predicate):m.eyeRay(source,()->original.call(source,look,blocks,entities,width,shape,predicate),()->original.call(m.weapon,m.anchor.sample().direction(),blocks,entities,width,shape,predicate));
  }
  return b.eyeRay(source,()->original.call(source,look,blocks,entities,width,shape,predicate),()->original.call(b.weapon,b.anchor.sample().direction(),blocks,entities,width,shape,predicate));
 }
 @WrapMethod(method="raycastFromEyeWithAimAssist",remap=false)
 private static RaycastTools.TargetResult ironsNouveau$assist(Entity source,double range,double width,Predicate<Entity> predicate,Operation<RaycastTools.TargetResult> original){
  var b=GunBinding.current();if(b==null)return original.call(source,range,width,predicate);
  return b.eyeRay(source,()->original.call(source,range,width,predicate),()->original.call(b.weapon,range,width,predicate));
 }
}
