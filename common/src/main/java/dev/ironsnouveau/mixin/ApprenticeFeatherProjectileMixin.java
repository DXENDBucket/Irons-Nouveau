package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.featherrush.FeatherRushProjectileEntity",remap=false)
public abstract class ApprenticeFeatherProjectileMixin implements FeatherFlight {
 @Shadow private int backwardTicksRemaining;
 @Shadow private boolean forwardDirectionFixed;
 @Shadow private Vec3 forwardDirection;
 @Unique private ExecutionAnchor ironsNouveau$aim;
 @Unique private double ironsNouveau$speed=1;
 public void ironsNouveau$straight(Vec3 direction,double speed){backwardTicksRemaining=0;forwardDirection=direction.normalize();forwardDirectionFixed=true;ironsNouveau$speed=speed;var e=(Entity)(Object)this;e.setDeltaMovement(forwardDirection.scale(1.75*speed));net.minecraft.world.entity.projectile.ProjectileUtil.rotateTowardsMovement(e,1);e.setOldPosAndRot();}
 @Inject(method="<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)V",at=@At("RETURN"),remap=false)
 private void ironsNouveau$emission(EntityType<?> type,Level world,LivingEntity actor,CallbackInfo ci){var f=FeatherScope.current();if(f!=null){ironsNouveau$aim=f.anchor();CelestialOrigin.bind((Entity)(Object)this,f.ctx(),f.anchor());((Projectile)(Object)this).setOwner(f.ctx().damageOwner());}}
 @Inject(method="lockForwardDirectionByOwnerLook",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$lock(CallbackInfo ci){if(ironsNouveau$aim!=null){forwardDirection=ironsNouveau$aim.sample().direction().normalize();forwardDirectionFixed=true;ci.cancel();}}
 @Inject(method="updateVelocity",at=@At("RETURN"),remap=false)
 private void ironsNouveau$speed(CallbackInfo ci){if(ironsNouveau$speed!=1){var e=(Entity)(Object)this;e.setDeltaMovement(e.getDeltaMovement().scale(ironsNouveau$speed));}}
}
