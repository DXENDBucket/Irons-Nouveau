package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.minecraft.world.level.*;
import net.minecraft.server.level.ServerLevel;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tirovolley.TiroVolley",remap=false)
public abstract class ApprenticeTiroPoseMixin {
 @WrapOperation(method={"pickSpawnPosition","generateCandidate","findRandomForwardTarget"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getEyePosition()Lnet/minecraft/world/phys/Vec3;",remap=true),remap=false)
 private static Vec3 ironsNouveau$eye(LivingEntity actor,Operation<Vec3> original){var s=TiroScope.current();return s==null?original.call(actor):s.origin();}
 @WrapOperation(method={"generateCandidate","findRandomForwardTarget"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getViewVector(F)Lnet/minecraft/world/phys/Vec3;",remap=true),remap=false)
 private static Vec3 ironsNouveau$direction(LivingEntity actor,float partial,Operation<Vec3> original){var s=TiroScope.current();return s==null?original.call(actor,partial):s.direction();}
 @WrapOperation(method={"findNearestNearbyTarget","findRandomForwardTarget"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getBoundingBox()Lnet/minecraft/world/phys/AABB;",remap=true),remap=false)
 private static AABB ironsNouveau$box(LivingEntity actor,Operation<AABB> original){var s=TiroScope.current();var b=original.call(actor);return s==null?b:b.move(s.origin().subtract(actor.getEyePosition()));}
 @WrapOperation(method="generateCandidate",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/RotationTools;calculateBehindPosition(Lnet/minecraft/world/entity/Entity;DDD)Lnet/minecraft/world/phys/Vec3;",remap=false),remap=false)
 private static Vec3 ironsNouveau$offset(Entity actor,double back,double side,double up,Operation<Vec3> original){var s=TiroScope.current();return s==null?original.call(actor,back,side,up):s.offset(back,side,up);}
 @WrapOperation(method={"findRandomForwardTarget","lambda$findNearestNearbyTarget$4"},at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/RaycastTools;hasLineOfSight(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Z",remap=false),remap=false)
 private static boolean ironsNouveau$visible(Level world,Entity from,Entity target,Operation<Boolean> original){var s=TiroScope.current();if(s==null)return original.call(world,from,target);var end=jp.aquafactory.apprenticecodex.utility.RaycastTools.getEntityTargetPosition(target);return world.clip(new ClipContext(s.origin(),end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,from)).getType()==HitResult.Type.MISS;}
 @WrapOperation(method={"lambda$findNearestNearbyTarget$3","lambda$findNearestNearbyTarget$5"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/Entity;distanceToSqr(Lnet/minecraft/world/entity/Entity;)D",remap=true),remap=false)
 private static double ironsNouveau$distance(Entity target,Entity actor,Operation<Double> original){var s=TiroScope.current();return s==null?original.call(target,actor):target.position().distanceToSqr(s.origin());}
 @WrapOperation(method="spawnMusket",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z",remap=true),remap=false)
 private boolean ironsNouveau$spawn(ServerLevel world,Entity entity,Operation<Boolean> original){var s=TiroScope.current();if(s!=null&&s.context()!=null){CelestialOrigin.bind(entity,s.context(),s.anchor());}return original.call(world,entity);}
}
