package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeRainAccess;
import dev.arsconflux.api.execution.*;
import jp.aquafactory.apprenticecodex.spell.gracedrain.GracedRainCloudEntity;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.item.curios.craftsmansdelight.CraftsmansDelight;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
/** A real native rain cloud; channel ownership is separate from the followed recipient. */
public final class GracedRainAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution raw,HitResult hit){
  var ctx=raw.withTarget(hit);Entity target=hit instanceof EntityHitResult e?e.getEntity():null;
  BlockPos block=hit instanceof BlockHitResult b&&hit.getType()==HitResult.Type.BLOCK?b.getBlockPos():null;
  if(target==null&&block==null)return false;
  var access=(ApprenticeRainAccess)ctx.spell();int radius=access.ironsNouveau$radius(ctx.level(),ctx.caster())+(int)AugmentScaling.radius(ctx.stats().getAoeMultiplier());
  var initial=target!=null?target.position():block.getCenter();if(!loaded(ctx,initial,radius))return false;
  if(block!=null&&GracedRainCloudEntity.findBlockAnchorCloudPosition(ctx.world(),block).isEmpty())return false;
  int duration=EffectResources.ticks(ctx.spell().getCastTime(ctx.level())*ctx.duration());
  var cloud=new GracedRainCloudEntity(EntityRegistry.GRACED_RAIN_CLOUD.get(),ctx.world(),ctx.caster());
  cloud.setCombatOwnerUuid(ctx.damageOwner().getUUID());cloud.setEffectRadiusBlocks(radius);cloud.setGrowthIntervalTicks(access.ironsNouveau$growth(ctx.level(),ctx.caster()));cloud.setHealAmount(access.ironsNouveau$heal(ctx.level(),ctx.caster()));
  if(target!=null)cloud.setFollowTarget(target);else cloud.setAnchorBlock(ctx.world(),block);
  NaturePayload.bind(cloud,ctx,cloud.position());
  var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),duration);
  var driver=new CastExecution(){
   int age;boolean movement;
   public java.util.List<ExecutionClaim> claims(CastSession session){return java.util.List.of(ExecutionClaim.channel(ctx.caster()));}
   public boolean start(CastSession session){
    if(!EffectResources.spawnOnce(ctx,cloud,duration+2))return false;updateMovement(session);
    ctx.spell().getCastStartSound().ifPresent(sound->ctx.world().playSound(null,cloud.blockPosition(),sound,net.minecraft.sounds.SoundSource.PLAYERS,.7f,1));return true;
   }
   public boolean tick(CastSession session){
    if(cloud.isRemoved()||!session.permitted()||!ctx.caster().isAlive()||ctx.caster().level()!=ctx.world())return true;
    if(target!=null&&(!target.isAlive()||target.isRemoved()||target.level()!=ctx.world()))return true;
    if(!loaded(ctx,target==null?block.getCenter():target.position(),radius))return true;
    if(age>0&&age%10==0){if(!session.activate(()->true))return true;updateMovement(session);}++age;return false;
   }
   private void updateMovement(CastSession session){
    boolean slow=!CraftsmansDelight.isEquippedBy(ctx.caster());if(slow==movement)return;movement=slow;
    if(slow)MovementRestrictions.begin(ctx.caster(),session.id(),session.remainingTicks());else MovementRestrictions.end(ctx.caster(),session.id());
   }
   public void close(CastSession session,CastSession.EndReason reason){MovementRestrictions.end(ctx.caster(),session.id());cloud.releaseWeapon();}
  };
  return CastSessions.start(new CastSession(ctx.world(),ctx.context(),plan,()->new CastAim(cloud.position(),new Vec3(0,-1,0),target==null?null:target.getUUID()),driver,ignored->{}).billing(TriggerMana.of(ctx.context()),true));
 }
 private static boolean loaded(Resolution ctx,Vec3 center,int radius){
  var p=BlockPos.containing(center);if(ctx.world().isOutsideBuildHeight(p)||!ctx.world().getWorldBorder().isWithinBounds(p))return false;
  for(int x:new int[]{-radius,radius})for(int z:new int[]{-radius,radius})if(!ctx.world().hasChunkAt(p.offset(x,0,z)))return false;
  return true;
 }
}
