package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeRemoteEyeAccess;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.remoteeye.RemoteEyeSync;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

/** Native body anchoring and camera controller own the complete player lifecycle. */
public final class RemoteEyeAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer actor) || actor.isPassenger()) return false;
        var data = Capabilities.getSpellDataOrNull(actor);
        if (data == null || !ctx.spell().checkPreCastConditions(ctx.world(), ctx.level(), actor, new MagicData())) return false;
        int ticks = EffectResources.ticks(((ApprenticeRemoteEyeAccess) ctx.spell())
                .ironsNouveau$duration(ctx.level(), ctx.caster()) * ctx.duration());
        // Duration belongs to the payer; the body/camera anchor belongs to the recipient.
        data.edit(CodexSpellStateTypeRegister.REMOTE_EYE_STATE, state -> {
            state.activeUntilGameTime = ctx.world().getGameTime() + ticks;
            state.activeDurationTicks = ticks;
            state.anchorX = actor.getX(); state.anchorY = actor.getY(); state.anchorZ = actor.getZ();
            state.anchorYaw = actor.getYRot(); state.anchorPitch = actor.getXRot();
        });
        RemoteEyeSync.syncToClient(actor, data.get(CodexSpellStateTypeRegister.REMOTE_EYE_STATE));
        return true;
    }
}
