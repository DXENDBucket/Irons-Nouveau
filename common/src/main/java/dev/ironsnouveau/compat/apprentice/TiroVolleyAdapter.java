package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.*;
import dev.arsconflux.api.execution.*;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.SchoolDamage;
import jp.aquafactory.apprenticecodex.spell.tirovolley.TiroVolley;
import net.minecraft.world.phys.HitResult;
public final class TiroVolleyAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution raw,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(raw,hit);if(anchor==null)return false;
  var ctx=raw.withTarget(hit).withExecutor(anchor.entity());var schools=SchoolDamage.current();
  int duration=EffectResources.ticks(ctx.spell().getCastTime(ctx.level())*ctx.duration());
  var data=new TiroVolley.TiroVolleyCastData();((ApprenticeTiroDataAccess)data).ironsNouveau$start(ctx.world().getGameTime());
  var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),duration);
  var driver=new CastExecution(){
   int age;
   public java.util.List<ExecutionClaim> claims(CastSession s){return anchor.entity()==null?java.util.List.of():java.util.List.of(ExecutionClaim.channel(anchor.entity()));}
   public boolean start(CastSession s){var p=anchor.sample().origin();ctx.spell().getCastStartSound().ifPresent(sound->ctx.world().playSound(null,p.x,p.y,p.z,sound,net.minecraft.sounds.SoundSource.PLAYERS,.7f,1));MovementRestrictions.begin(anchor.entity(),s.id(),duration);return true;}
   public boolean tick(CastSession s){
    if(!anchor.valid(ctx.world(),ctx.context()))return true;
    if(age>0&&age%10==0&&!s.activate(()->true))return true;++age;
    TiroScope.of(ctx,anchor).run(()->SpellPower.during(ctx.context(),schools,()->NativeSpellDamage.during(ctx.context(),schools,()->EffectResources.paidChildren(ctx,80,()->{
     ((ApprenticeTiroAccess)ctx.spell()).ironsNouveau$spawn(ctx.world(),ctx.level(),ctx.caster(),data);return true;
    }))));return false;
   }
   public void close(CastSession s,CastSession.EndReason reason){MovementRestrictions.end(anchor.entity(),s.id());data.reset();}
  };
  return CastSessions.start(new CastSession(ctx.world(),ctx.context(),plan,()->{var p=anchor.sample();return new CastAim(p.origin(),p.direction(),anchor.entity()==null?null:anchor.entity().getUUID());},driver,ignored->{}).billing(TriggerMana.of(ctx.context()),true));
 }
}
