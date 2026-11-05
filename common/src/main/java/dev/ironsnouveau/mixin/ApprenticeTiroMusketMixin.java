package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import net.minecraft.world.entity.*;
import net.minecraft.server.level.ServerLevel;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tirovolley.TiroVolleyMusketEntity",remap=false)
public abstract class ApprenticeTiroMusketMixin {
 @WrapMethod(method="tickOnServer",remap=false)
 private void ironsNouveau$tick(ServerLevel world,Operation<Void> original){var e=(Entity)(Object)this;if(!CelestialOrigin.managed(e)){original.call(world);return;}CelestialOrigin.run(e,()->TiroScope.of(e).run(()->original.call(world)));}
 @WrapOperation(method={"setup","tickOnServer"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getYRot()F",remap=true),remap=false)
 private float ironsNouveau$yaw(LivingEntity actor,Operation<Float> original){var s=TiroScope.current();return s==null?original.call(actor):(float)Math.toDegrees(Math.atan2(-s.direction().x,s.direction().z));}
 @WrapOperation(method={"setup","tickOnServer"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getXRot()F",remap=true),remap=false)
 private float ironsNouveau$pitch(LivingEntity actor,Operation<Float> original){var s=TiroScope.current();return s==null?original.call(actor):(float)-Math.toDegrees(Math.atan2(s.direction().y,s.direction().horizontalDistance()));}
}
