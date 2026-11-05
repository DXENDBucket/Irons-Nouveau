package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.fujin.FujinKatanaEntity",remap=false)
public abstract class ApprenticeFujinPoseMixin {
 @WrapOperation(method="tickOnServer",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getYRot()F",remap=true),remap=false)
 private float ironsNouveau$yaw(LivingEntity owner,Operation<Float> original){var b=GunBinding.current();return b==null?original.call(owner):b.yaw();}
 @WrapOperation(method="tickOnServer",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getXRot()F",remap=true),remap=false)
 private float ironsNouveau$pitch(LivingEntity owner,Operation<Float> original){var b=GunBinding.current();return b==null?original.call(owner):b.pitch();}
 @WrapOperation(method="fireSlash",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z",remap=true),remap=false)
 private boolean ironsNouveau$child(Level world,Entity blade,Operation<Boolean> original){
  var b=GunBinding.current();if(b!=null)CelestialOrigin.bind(blade,b.ctx,b.anchor);
  return original.call(world,blade);
 }
}
