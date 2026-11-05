package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeArcaneBeamAccess;
import dev.arsconflux.api.execution.*;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.arcanebeam.ArcaneBeamEntity;
import net.minecraft.world.phys.HitResult;
/** Native beam rendering/damage, anchored independently from the payer. */
public final class ArcaneBeamAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(ctx,hit);if(anchor==null)return false;
  var selected=ctx.withTarget(hit).withExecutor(anchor.entity());
  int duration=EffectResources.ticks(ctx.spell().getEffectiveCastTime(ctx.level(),ctx.caster())*ctx.duration());
  var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),duration);
  var driver=new CastExecution(){
   ArcaneBeamEntity beam;int age;boolean started;
   public java.util.List<ExecutionClaim> claims(CastSession s){return anchor.entity()==null?java.util.List.of():java.util.List.of(ExecutionClaim.channel(anchor.entity()));}
   private void pose(){var p=anchor.sample();var origin=anchor.entity()==null?p.origin():p.origin().add(0,-.7,0).add(p.direction().scale(.75));ApprenticeAnchors.place(beam,origin,p.direction());beam.updateLength(32,ctx.world());}
   public boolean start(CastSession s){
    if(!anchor.valid(ctx.world(),selected.context()))return false;
    beam=new ArcaneBeamEntity(EntityRegistry.ARCANE_BEAM.get(),ctx.world(),ctx.damageOwner());
    var access=(ApprenticeArcaneBeamAccess)ctx.spell();float damage=access.ironsNouveau$damage(ctx.level(),ctx.caster());
    damage*=1+access.ironsNouveau$charge(ctx.level(),ctx.caster())*EnderPlatform.charges(ctx.caster())/100f;
    beam.setDamage(damage);beam.setup(816482559,-2132956417,32,.25f);pose();beam.setOldPosAndRot();
    CelestialOrigin.bind(beam,selected,anchor);
    if(!EffectResources.spawnOnce(selected,beam,duration+2))return false;
    started=true;MovementRestrictions.begin(anchor.entity(),s.id(),duration);
    ctx.spell().getCastStartSound().ifPresent(sound->ctx.world().playSound(null,beam.blockPosition(),sound,net.minecraft.sounds.SoundSource.PLAYERS,.7f,1));return true;
   }
   public boolean tick(CastSession s){
    if(beam==null||beam.isRemoved()||!anchor.valid(ctx.world(),s.context()))return true;
    if(++age%10==0&&!s.activate(()->true))return true;pose();return false;
   }
   public void close(CastSession s,CastSession.EndReason reason){if(beam!=null)beam.discard();MovementRestrictions.end(anchor.entity(),s.id());if(started)EnderPlatform.consumeCharges(ctx.caster());}
  };
  return CastSessions.start(new CastSession(ctx.world(),selected.context(),plan,()->{var p=anchor.sample();return new CastAim(p.origin(),p.direction(),anchor.entity()==null?null:anchor.entity().getUUID());},driver,ignored->{}).billing(TriggerMana.of(selected.context()),true));
 }
}
