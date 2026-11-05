package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.item.spellsideedge.SpellSideEdge;
import jp.aquafactory.apprenticecodex.spell.edgedancer.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
/** Native inventory/recast manager owns the mirror and restores the physical offhand. */
public final class EdgeDancerAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  if(!(ctx.caster() instanceof ServerPlayer player)||!(hit instanceof EntityHitResult e)||e.getEntity()!=player)return false;
  if(Capabilities.getSpellDataOrNull(player)==null)return false;
  if(EdgeDancerManager.hasActiveEdgeDancer(player))return EdgeDancerManager.deactivate(player,true);
  if(!SpellSideEdge.isSpellSideEdge(player.getMainHandItem())||player.getInventory().offhand.isEmpty())return false;
  player.getPersistentData().putBoolean(EquipmentCooldowns.KEY,true);
  BoundWeaponScope.run(ctx.duration(),()->EdgeDancerManager.activate(player,ctx.level(),CastSource.SPELLBOOK,MagicData.getPlayerMagicData(player),(EdgeDancer)ctx.spell()));
  boolean active=EdgeDancerManager.hasActiveEdgeDancer(player);if(!active)player.getPersistentData().remove(EquipmentCooldowns.KEY);return active;
 }
}
