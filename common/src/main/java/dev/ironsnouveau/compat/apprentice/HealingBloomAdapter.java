package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.ApprenticeBloomAccess;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.healingbloom.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;
/** Permanent native emplacement: never given a temporary channel lease. */
public final class HealingBloomAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  var target=IcePlacement.target(ctx,hit);if(target==null)return false;
  var pos=target.getHitBlockPos();
  if(pos==null||!ctx.world().hasChunkAt(pos)||!ctx.world().hasChunkAt(pos.above()))return false;
  // Validate candidates through the public spell's native restore path, avoiding class access to its package-private helper.
  var access=(ApprenticeBloomAccess)ctx.spell();var data=new io.redspace.ironsspellbooks.api.magic.MagicData();
  var castData=new HealingBloom.HealingBloomCastData();data.setAdditionalCastData(castData);
  var candidate=ctx.world().getBlockState(pos).canBeReplaced()?pos:pos.relative(target.getHitFace());
  java.util.Optional<?> placement=java.util.Optional.empty();
  for(int down=0;down<=(target.getHitFace()==net.minecraft.core.Direction.UP?0:1);down++){
   ((dev.ironsnouveau.mixin.ApprenticeBloomDataAccess)castData).ironsNouveau$position(candidate.below(down));
   placement=access.ironsNouveau$restore(ctx.world(),data);if(placement.isPresent())break;
  }
  if(placement.isEmpty())return false;
  var p=(dev.ironsnouveau.mixin.ApprenticeBloomPlacementResult)placement.get();
  if(ctx.world().isOutsideBuildHeight(p.ironsNouveau$block().above())||!ctx.world().getWorldBorder().isWithinBounds(p.ironsNouveau$block())
    ||!ctx.world().getEntitiesOfClass(HealingBloomEntity.class,p.ironsNouveau$box().inflate(.1),e->e.isAlive()).isEmpty())return false;
  if(ctx.caster() instanceof ServerPlayer player){
   if(!ctx.world().mayInteract(player,p.ironsNouveau$block())||!ctx.world().mayInteract(player,p.ironsNouveau$block().above()))return false;
   if(HealingBloomManager.hasManagedBloom(player)&&!player.isShiftKeyDown())return false;
  }
  var bloom=new HealingBloomEntity(EntityRegistry.HEALING_BLOOM.get(),ctx.world());
  bloom.setOwner(ctx.caster());bloom.setAnchorPos(p.ironsNouveau$block());bloom.setEffectRange(access.ironsNouveau$range(ctx.level(),ctx.caster())+(int)dev.ironsnouveau.bridge.AugmentScaling.radius(ctx.stats().getAoeMultiplier()));
  bloom.setBloomMaxHealth(access.ironsNouveau$health(ctx.level(),ctx.caster()));bloom.setFruitGrowthInterval(access.ironsNouveau$fruit(ctx.level(),ctx.caster()));
  bloom.moveTo(p.ironsNouveau$center().x,p.ironsNouveau$center().y,p.ironsNouveau$center().z,ctx.caster().getYHeadRot(),0);
  NaturePayload.bind(bloom,ctx.withTarget(hit),p.ironsNouveau$center());
  if(!ctx.world().addFreshEntity(bloom))return false;
  if(ctx.caster() instanceof ServerPlayer player)HealingBloomManager.registerBloom(player,bloom,player.isShiftKeyDown());
  return true;
 }
}
