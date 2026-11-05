package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.arsconflux.api.execution.*;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.spell.lockonray.LockOnRayCastData;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
/** Full native callbacks and private cast data; actual actors never lend their global Iron cast state. */
public final class HolyChannelExecution implements CastExecution,ApprenticeChannelScope.Frame {
 private final Resolution ctx;private final ExecutionAnchor anchor;private final HolyChannelAdapter.Kind kind;private final Entity target;
 private final MagicData data=new MagicData();private final SchoolWeights schools=SchoolDamage.current();private final int duration;
 private static final java.util.Set<LivingEntity> IDOL_ACTORS=java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>());
 private boolean idolRegistered;
 private boolean idol(){return kind==HolyChannelAdapter.Kind.IDOL;}
 private boolean idolReady(){return actor() instanceof net.minecraft.server.level.ServerPlayer player && jp.aquafactory.apprenticecodex.item.curios.undyingemblem.UndyingEmblemRuntime.isEquipped(player) && jp.aquafactory.apprenticecodex.item.curios.undyingemblem.UndyingEmblemRuntime.isOnCooldown(player);}
 private int age;private boolean stopped,started,movement;private ManaChargePools.Kind pool=ManaChargePools.Kind.UNSUPPORTED;
 public HolyChannelExecution(Resolution ctx,ExecutionAnchor anchor,HolyChannelAdapter.Kind kind,Entity target,int duration){this.ctx=ctx;this.anchor=anchor;this.kind=kind;this.target=target;this.duration=duration;}
 public Resolution resolution(){return ctx;}public MagicData data(){return data;}public LivingEntity actor(){return anchor.entity()==null?ctx.caster():anchor.entity();}
 public Vec3 direction(){return anchor.sample().direction();}
 public Vec3 eyes(){var p=anchor.sample();return atPosition()?p.origin().add(0,.4,0).subtract(p.direction().scale(.5)):p.origin();}
 public int elapsed(){return age;}public boolean repair(){return kind==HolyChannelAdapter.Kind.MENDING;}public boolean charge(){return kind==HolyChannelAdapter.Kind.CHARGE;}public boolean ray(){return kind==HolyChannelAdapter.Kind.RAY;}public boolean atPosition(){return anchor.entity()==null;}public void cancel(){stopped=true;}public ManaChargePools.Kind restorePool(){return pool;}
 public boolean prepare(){
  if(idol() && (!idolReady() || IDOL_ACTORS.contains(actor()) || (MagicData.getPlayerMagicData(actor()).isCasting() && ctx.spell().getSpellId().equals(MagicData.getPlayerMagicData(actor()).getCastingSpellId()))))return false;
  data.getSyncedData();data.initiateCast(ctx.spell(),ctx.level(),duration,CastSource.NONE,"");
  if(charge()){pool=ManaChargePools.kind(ctx,actor());return pool!=ManaChargePools.Kind.UNSUPPORTED;}
  if(ray()){data.setAdditionalCastData(new LockOnRayCastData(target));return true;}
  return scoped(()->ctx.spell().checkPreCastConditions(ctx.world(),ctx.level(),actor(),data));
 }
 private boolean scoped(java.util.function.BooleanSupplier action){return ApprenticeChannelScope.call(this,()->SpellPower.during(ctx.context(),schools,()->NativeSpellDamage.during(ctx.context(),schools,()->EffectResources.paidChildren(ctx,60,action))));}
 public java.util.List<ExecutionClaim> claims(CastSession s){return anchor.entity()==null?java.util.List.of():java.util.List.of(ExecutionClaim.channel(anchor.entity()));}
 public boolean start(CastSession s){
  if(!anchor.valid(ctx.world(),s.context()))return false;
  if(idol()){if(!idolReady()||!IDOL_ACTORS.add(actor()))return false;idolRegistered=true;}
  started=true;
  scoped(()->{ctx.spell().onServerPreCast(ctx.world(),ctx.level(),actor(),data);ctx.spell().onServerCastTick(ctx.world(),ctx.level(),actor(),data);if(idol())ctx.spell().onCast(ctx.world(),ctx.level(),actor(),CastSource.NONE,data);return true;});
  if(stopped)return false;
  updateMovement(s);return true;
 }
 public boolean tick(CastSession s){
  if(stopped||!anchor.valid(ctx.world(),s.context())||!s.permitted()||(idol()&&!idolReady()))return true;
  if(target!=null&&(!target.isAlive()||target.isRemoved()||target.level()!=ctx.world()||!ctx.world().hasChunkAt(target.blockPosition())||dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),target)))return true;
  ++age;data.handleCastDuration();
  if(age%10==0){
   if(!s.activate(()->{if(idol())return scoped(()->{if(!idolReady())return false;ctx.spell().onCast(ctx.world(),ctx.level(),actor(),CastSource.NONE,data);return true;});return true;}))return true;
   updateMovement(s);
  }
  scoped(()->{ctx.spell().onServerCastTick(ctx.world(),ctx.level(),actor(),data);return true;});return stopped;
 }
 private void updateMovement(CastSession s){
  boolean slow=anchor.entity()!=null&&(!repair()||!jp.aquafactory.apprenticecodex.item.curios.craftsmansdelight.CraftsmansDelight.isEquippedBy(actor()));
  if(slow==movement)return;movement=slow;if(slow)MovementRestrictions.begin(anchor.entity(),s.id(),s.remainingTicks());else MovementRestrictions.end(anchor.entity(),s.id());
 }
 public void close(CastSession s,CastSession.EndReason reason){
  MovementRestrictions.end(anchor.entity(),s.id());
  if(idolRegistered){IDOL_ACTORS.remove(actor());idolRegistered=false;}
  if(started)scoped(()->{ctx.spell().onServerCastComplete(ctx.world(),ctx.level(),actor(),data,reason!=CastSession.EndReason.COMPLETED&&reason!=CastSession.EndReason.EXPIRED);return true;});
  data.resetAdditionalCastData();data.resetCastingState();
 }
}
