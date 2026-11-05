package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.arsconflux.api.execution.*;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.featherrush.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.HitResult;
public final class FeatherRushAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution raw,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(raw,hit);if(anchor==null)return false;
  var ctx=raw.withTarget(hit).withExecutor(anchor.entity());var actor=anchor.entity()==null?ctx.caster():anchor.entity();
  if(anchor.entity()!=null&&!ctx.world().getEntitiesOfClass(FeatherRushWingEntity.class,actor.getBoundingBox().inflate(4),e->!e.isRemoved()&&e.getOwner()==actor).isEmpty())return false;
  int duration=EffectResources.ticks(ctx.spell().getCastTime(ctx.level())*ctx.duration());
  var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),duration);
  var scope=new FeatherScope(ctx,anchor);var spell=(FeatherRush)ctx.spell();var data=new MagicData();
  var driver=new CastExecution(){
   FeatherRushWingEntity wing;int age;boolean gravityApplied;boolean originalGravity;boolean started;
   public java.util.List<ExecutionClaim> claims(CastSession s){return anchor.entity()==null?java.util.List.of():java.util.List.of(ExecutionClaim.channel(actor));}
   public boolean start(CastSession s){
    wing=new FeatherRushWingEntity(EntityRegistry.FEATHER_RUSH_WING.get(),ctx.world(),actor);
    ((AnchoredWeaponState)wing).ironsNouveau$anchor(anchor);FeatherWingPose.place(wing,anchor);wing.setOldPosAndRot();
    originalGravity=actor.isNoGravity();if(!EffectResources.spawnOnce(ctx,wing,duration+1))return false;
    started=true;MovementRestrictions.begin(anchor.entity(),s.id(),duration);return true;
   }
   public boolean tick(CastSession s){
    if(wing.isRemoved()||!anchor.valid(ctx.world(),ctx.context()))return true;
    if(age>0&&age%10==0&&!s.activate(()->true))return true;++age;
    FeatherWingPose.place(wing,anchor);
    scope.run(()->EffectResources.paidChildren(ctx,120,()->{spell.onCastTickWithWeapon(ctx.world(),ctx.level(),actor,data,wing);return true;}));
    if(anchor.entity()!=null && !(actor instanceof Player)){
     boolean suspend=!actor.onGround()&&!actor.isInWaterOrBubble()&&!actor.onClimbable()&&!actor.isPassenger()&&!actor.isFallFlying()&&!actor.isSwimming()&&!actor.isShiftKeyDown();
     if(suspend){actor.fallDistance=0;actor.setNoGravity(true);gravityApplied=true;var v=actor.getDeltaMovement();if(v.y<0)actor.setDeltaMovement(v.x,0,v.z);}
     else if(gravityApplied){actor.setNoGravity(originalGravity);gravityApplied=false;}
    }
    return false;
   }
   public void close(CastSession s,CastSession.EndReason reason){
    MovementRestrictions.end(anchor.entity(),s.id());if(wing==null||!started){if(wing!=null)wing.discard();return;}
    scope.run(()->spell.onCastCompleteWithWeapon(ctx.world(),ctx.level(),actor,data,true,wing));
    if(anchor.entity()!=null&&(gravityApplied||originalGravity))actor.setNoGravity(originalGravity);
    wing.releaseWeapon();
   }
  };
  return CastSessions.start(new CastSession(ctx.world(),ctx.context(),plan,()->{var a=anchor.sample();return new CastAim(a.origin(),a.direction(),anchor.entity()==null?null:anchor.entity().getUUID());},driver,ignored->{}).billing(TriggerMana.of(ctx.context()),true));
 }
}
