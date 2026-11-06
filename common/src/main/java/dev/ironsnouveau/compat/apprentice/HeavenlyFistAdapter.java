package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeFistAccess;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.heavenlyfist.HeavenlyFistFistEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.*;
public final class HeavenlyFistAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution raw,HitResult hit){
  var ctx=raw.withTarget(hit);Vec3 center;
  if(hit instanceof EntityHitResult selected)center=selected.getEntity().getBoundingBox().getCenter();
  else if(hit instanceof BlockHitResult block&&hit.getType()==HitResult.Type.BLOCK)center=block.getBlockPos().relative(block.getDirection()).getCenter();
  else return false;
  var pos=BlockPos.containing(center);if(!ctx.world().hasChunkAt(pos)||ctx.world().isOutsideBuildHeight(pos)||!ctx.world().getWorldBorder().isWithinBounds(pos))return false;
  var a=(ApprenticeFistAccess)ctx.spell();var fist=new HeavenlyFistFistEntity(EntityRegistry.HEAVENLY_FIST_FIST.get(),ctx.world(),ctx.damageOwner(),center,
   a.ironsNouveau$damage(ctx.level(),ctx.caster()),a.ironsNouveau$radius(ctx.level(),ctx.caster())+(float)dev.ironsnouveau.bridge.AugmentScaling.radius(ctx.stats().getAoeMultiplier()),a.ironsNouveau$capacity(ctx.level(),ctx.caster()));
  // Native geometry always strikes downwards; yaw decorates the fist without moving the locked hit.
  fist.setYRot(ctx.caster().getYHeadRot());fist.setXRot(0);NaturePayload.bind(fist,ctx,center);
  return EffectResources.spawnOnce(ctx,fist,32);
 }
}
