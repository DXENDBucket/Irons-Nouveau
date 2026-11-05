package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.FeatherScope;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.featherrush.FeatherRush",remap=false)
public abstract class ApprenticeFeatherSpellMixin {
 @WrapMethod(method="getDamage",remap=false)
 private float ironsNouveau$power(int rank,LivingEntity actor,Operation<Float> original){var f=FeatherScope.current();return original.call(rank,f==null?actor:f.ctx().caster());}
 @WrapMethod(method="getTargetRpm",remap=false)
 private int ironsNouveau$rate(int rank,LivingEntity actor,Operation<Integer> original){var f=FeatherScope.current();return original.call(rank,f==null?actor:f.ctx().caster());}
 @WrapOperation(method="onCastTickWithWeapon",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;",remap=true),remap=false)
 private Vec3 ironsNouveau$aim(LivingEntity actor,Operation<Vec3> original){var f=FeatherScope.current();return f==null?original.call(actor):f.anchor().sample().direction();}
 @WrapOperation(method="getBackwardDirection",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/RotationTools;getFlatForward(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/phys/Vec3;",remap=false),remap=false)
 private Vec3 ironsNouveau$back(LivingEntity actor,Operation<Vec3> original){var f=FeatherScope.current();if(f==null)return original.call(actor);var d=f.anchor().sample().direction();var flat=new Vec3(d.x,0,d.z);return flat.lengthSqr()<1e-8?Vec3.directionFromRotation(0,actor.getYHeadRot()):flat.normalize();}
 @Inject(method={"markActiveState","clearActiveState"},at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$positionState(CallbackInfo ci){var f=FeatherScope.current();if(f!=null&&(f.anchor().entity()==null||!(f.anchor().entity() instanceof net.minecraft.world.entity.player.Player)))ci.cancel();}
}
