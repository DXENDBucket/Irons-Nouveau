package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import jp.aquafactory.apprenticecodex.spell.callbroom.CallBroomDeploymentManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
/** Native equipped-item binding, mounting, recall, logout and repair behavior remain intact. */
public final class CallBroomAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  return ctx.caster() instanceof ServerPlayer player&&hit instanceof EntityHitResult e&&e.getEntity()==player
    &&CallBroomDeploymentManager.execute(player);
 }
}
