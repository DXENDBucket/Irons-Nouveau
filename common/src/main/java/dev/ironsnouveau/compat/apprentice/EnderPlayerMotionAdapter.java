package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

/** Native player state owns jump limits, evasion input, visuals and cleanup. */
public final class EnderPlayerMotionAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer actor)
                || actor.isPassenger() && ctx.spell().getSpellId().endsWith(":mirage_avoidance")
                || Capabilities.getSpellDataOrNull(actor) == null) return false;
        // Do not borrow or reset another player's live Iron casting data.
        var data = new MagicData();
        if (!ctx.spell().checkPreCastConditions(ctx.world(), ctx.level(), actor, data)) return false;
        ctx.spell().onCast(ctx.world(), ctx.level(), actor, CastSource.NONE, data);
        return true;
    }
}
