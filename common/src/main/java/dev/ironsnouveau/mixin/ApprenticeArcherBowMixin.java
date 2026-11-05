package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.CelestialOrigin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.archermultiple.ArcherMultipleBowEntity",remap=false)
public abstract class ApprenticeArcherBowMixin {
 @WrapMethod(method="tickOnServer",remap=false)
 private void ironsNouveau$targets(ServerLevel world,Operation<Void> original){CelestialOrigin.run((Entity)(Object)this,()->original.call(world));}
 @WrapOperation(method={"tickOnServer","searchAutoTarget"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getYRot()F",remap=true),remap=false)
 private float ironsNouveau$head(LivingEntity owner,Operation<Float> original){return CelestialOrigin.managed((Entity)(Object)this)?owner.getYHeadRot():original.call(owner);}
 @Inject(method="fire",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$friendly(Entity target,Level world,CallbackInfo ci){if(!CelestialOrigin.allowed(target))ci.cancel();}
}
