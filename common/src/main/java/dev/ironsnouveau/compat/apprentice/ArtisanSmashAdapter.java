package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeFireSmashAccess;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.artisansmash.ArtisanSmashLauncherEntity;
import net.minecraft.world.phys.HitResult;
public final class ArtisanSmashAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(ctx,hit);if(anchor==null)return false;var pose=anchor.sample();
  var launcher=new ArtisanSmashLauncherEntity(EntityRegistry.ARTISAN_SMASH_LAUNCHER.get(),ctx.world(),ctx.damageOwner());
  var access=(ApprenticeFireSmashAccess)ctx.spell();launcher.setDamage(access.ironsNouveau$damage(ctx.level(),ctx.caster()));
  launcher.setSplashRadius((float)(access.ironsNouveau$radius(ctx.level(),ctx.caster())+AugmentScaling.radius(ctx.stats().getAoeMultiplier())));launcher.setSpeed(1.5f);
  var right=pose.direction().cross(new net.minecraft.world.phys.Vec3(0,1,0)).normalize();
  var origin=anchor.entity()==null?pose.origin():pose.origin().add(pose.direction().scale(.5)).add(right.scale(.7)).add(0,-.25,0);
  ApprenticeAnchors.place(launcher,origin,pose.direction());launcher.setXRot(Math.max(-90,launcher.getXRot()-15));launcher.setOldPosAndRot();
  return EffectResources.paidChildren(ctx,220,()->{if(!EffectResources.spawnOnce(ctx,launcher,15))return false;launcher.fire(ctx.world());return true;});
 }
}
