package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeFireJetAccess;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.combustionjet.CombustionJetWaveEntity;
import net.minecraft.world.phys.HitResult;
public final class CombustionJetAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(ctx,hit);if(anchor==null)return false;var pose=anchor.sample();
  var wave=new CombustionJetWaveEntity(EntityRegistry.COMBUSTION_JET_WAVE.get(),ctx.world(),ctx.damageOwner());
  wave.setPos(pose.origin());((dev.ironsnouveau.mixin.ApprenticeFireWaveAccess)wave).ironsNouveau$spawn(pose.direction());
  var spell=(ApprenticeFireJetAccess)ctx.spell();wave.setDamage(spell.ironsNouveau$damage(ctx.level(),ctx.caster()));
  wave.setBurnDuration(EffectResources.ticks(spell.ironsNouveau$burn(ctx.level())*ctx.duration()));wave.setMaxTravelDistance(10);wave.shoot(pose.direction());
  return EffectResources.spawnOnce(ctx,wave,40);
 }
}
