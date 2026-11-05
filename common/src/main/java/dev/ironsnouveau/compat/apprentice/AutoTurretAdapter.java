package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.ApprenticeAutoTurretAccess;
import dev.ironsnouveau.casting.TriggerMana;
import dev.arsconflux.api.damage.NativeSpellDamage;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.PlacementHelper;
import jp.aquafactory.apprenticecodex.spell.autoturret.*;
import net.minecraft.world.phys.HitResult;
/** Native ammunition and owner lifecycle; no artificial duration for a permanent emplacement. */
public final class AutoTurretAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  var target=IcePlacement.target(ctx,hit);if(target==null)return false;
  var placement=PlacementHelper.resolve(ctx.world(),target,AutoTurretEntity::makePlacementAabb);if(placement.isEmpty())return false;
  var p=placement.get();
  if(!ctx.world().hasChunkAt(p.blockPos())||ctx.world().isOutsideBuildHeight(p.blockPos())||!ctx.world().getWorldBorder().isWithinBounds(p.blockPos())
    ||!ctx.world().getEntitiesOfClass(AutoTurretEntity.class,p.placementBox().inflate(.1)).isEmpty())return false;
  if(ctx.caster() instanceof net.minecraft.world.entity.player.Player player && (!ctx.world().mayInteract(player,p.blockPos())||!player.mayUseItemAt(p.blockPos(),net.minecraft.core.Direction.UP,net.minecraft.world.item.ItemStack.EMPTY)))return false;
  var access=(ApprenticeAutoTurretAccess)ctx.spell();var turret=new AutoTurretEntity(EntityRegistry.AUTO_TURRET.get(),ctx.world());
  turret.setOwner(ctx.caster());turret.setAnchorPos(p.blockPos());turret.setDamage(access.ironsNouveau$damage(ctx.level(),ctx.caster()));
  turret.setRestockData(access.ironsNouveau$count(ctx.level(),ctx.caster()),((AutoTurret)ctx.spell()).getRestockManaCost(ctx.level()));
  turret.setTurretMaxHealth(access.ironsNouveau$health(ctx.level()));
  turret.moveTo(p.center().x,p.center().y,p.center().z,ctx.caster().getYHeadRot(),0);turret.setYHeadRot(turret.getYRot());turret.setYBodyRot(turret.getYRot());
  CelestialOrigin.bind(turret,ctx,dev.arsconflux.api.execution.ExecutionAnchor.position(p.center(),ctx.caster().getLookAngle()));
  ((TurretAccount)turret).ironsNouveau$account(TriggerMana.of(ctx.context()));NativeSpellDamage.bind(turret,ctx.withTarget(hit).context());
  return ctx.world().addFreshEntity(turret);
 }
}
