package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import jp.aquafactory.apprenticecodex.item.curios.shootingstarmantle.ShootingStarMantleRuntime;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;
/** The native spell toggles the equipped mantle; it is not a star projectile. */
public final class WaveringStarAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){var anchor=ApprenticeAnchors.beneficial(ctx,hit);return anchor!=null&&anchor.entity() instanceof ServerPlayer player&&ShootingStarMantleRuntime.toggle(player);}
}
