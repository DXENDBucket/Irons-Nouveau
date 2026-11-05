package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.*;
import dev.arsconflux.api.execution.*;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.*;
import jp.aquafactory.apprenticecodex.entity.SummonWeaponEntity;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.thermalprocess.ThermalProcessThrowerEntity;
import jp.aquafactory.apprenticecodex.spell.thermalslice.ThermalSliceKatanaEntity;
import net.minecraft.world.phys.Vec3;
/** The native weapon remains the renderer and damage/processing engine. Core owns duration and payment. */
public final class ThermalWeaponExecution implements CastExecution {
 private final Resolution ctx;private final ExecutionAnchor anchor;private final boolean process;private final SchoolWeights schools=SchoolDamage.current();
 private SummonWeaponEntity weapon;private int age;private Vec3 dash;
 public ThermalWeaponExecution(Resolution ctx,ExecutionAnchor anchor,boolean process){this.ctx=ctx;this.anchor=anchor;this.process=process;}
 public java.util.List<ExecutionClaim> claims(CastSession s){return anchor.entity()==null?java.util.List.of():java.util.List.of(process?ExecutionClaim.channel(anchor.entity()):ExecutionClaim.action(anchor.entity()));}
 public boolean start(CastSession s){
  if(!anchor.valid(s.world(),s.context()))return false;
  if(process){
   var e=new ThermalProcessThrowerEntity(EntityRegistry.THERMAL_PROCESS_THROWER.get(),s.world(),s.damageOwner());var a=(ApprenticeFireProcessAccess)ctx.spell();
   e.setDamage(a.ironsNouveau$damage(ctx.level(),ctx.caster()));e.setSpellLevel(0);e.setRange(12);e.setBurnItemPerSecond(a.ironsNouveau$processing(ctx.level(),ctx.caster()));weapon=e;
  }else{
   var e=new ThermalSliceKatanaEntity(EntityRegistry.THERMAL_SLICE_KATANA.get(),s.world(),s.damageOwner());
   e.setDamage(((ApprenticeFireSliceAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster()));
   e.setThermalSunderedAmplifier(Math.max(0,ctx.level()-1));weapon=e;
   var dir=anchor.sample().direction();dash=new Vec3(dir.x,0,dir.z).normalize().scale(3.5/4);
  }
  ((AnchoredWeaponState)weapon).ironsNouveau$anchor(anchor);weapon.setCombatOwnerUuid(s.damageOwner().getUUID());
  ApprenticeAnchors.place(weapon,anchor.sample().origin(),anchor.sample().direction());weapon.setOldPosAndRot();
  NativeSpellDamage.bind(weapon,s.context());
  if(!EffectResources.spawnOnce(ctx,weapon,s.remainingTicks()+1))return false;
  if(process)MovementRestrictions.begin(anchor.entity(),s.id(),s.remainingTicks());else ((ThermalSliceKatanaEntity)weapon).setStandby();
  return true;
 }
 public boolean tick(CastSession s){
  if(weapon==null||weapon.isRemoved()||!anchor.valid(s.world(),s.context()))return true;++age;
  if(process){
   var p=anchor.sample();var right=p.direction().cross(new Vec3(0,1,0)).normalize();
   var origin=anchor.entity()==null?p.origin():p.origin().add(p.direction().scale(.5)).add(right.scale(-.7)).add(0,-.25,0);
   ApprenticeAnchors.place(weapon,origin,p.direction());
   if(age<10)return false;
   // First native ten-tick emission is prepaid by BridgeGlyph; no damage or processing after failed upkeep.
   if(age>10&&age%10==0&&!s.activate(()->true))return true;
   var access=(FireEmitterControl)weapon;access.ironsNouveau$attacking();
   power(()->access.ironsNouveau$emit(s.world(),s.caster(),origin.add(p.direction().scale(12.65))));
   if(age%20==10)ctx.spell().getCastFinishSound().ifPresent(sound->s.world().playSound(null,weapon.getX(),weapon.getY(),weapon.getZ(),sound,net.minecraft.sounds.SoundSource.PLAYERS,.7f,1));
  }else{
   var blade=(ThermalSliceKatanaEntity)weapon;var actor=anchor.entity();
   if(!blade.isSlashed()){
    if(actor!=null&&!actor.isPassenger()&&age<=4){
     var before=actor.position();actor.move(net.minecraft.world.entity.MoverType.SELF,dash);
     actor.hasImpulse=true;actor.hurtMarked=true;
     if(actor instanceof net.minecraft.server.level.ServerPlayer player)player.connection.teleport(actor.getX(),actor.getY(),actor.getZ(),actor.getYRot(),actor.getXRot());
     if(actor.position().distanceToSqr(before)<dash.lengthSqr()*.5)age=4;
    }
    if(actor==null||actor.isPassenger()||age>=4)power(()->blade.slash(s.world()));
   }
  }
  return false;
 }
 private void power(Runnable r){SpellPower.during(ctx.context(),schools,()->NativeSpellDamage.during(ctx.context(),schools,()->{r.run();return true;}));}
 public void close(CastSession s,CastSession.EndReason reason){if(process)MovementRestrictions.end(anchor.entity(),s.id());if(weapon!=null)weapon.releaseWeapon();}
}
