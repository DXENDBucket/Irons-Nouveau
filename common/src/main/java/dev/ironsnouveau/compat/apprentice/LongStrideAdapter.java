package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.execution.ExecutionClaim;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.platform.Effects;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.HitResult;
import java.util.*;

/** Reuses native movement status and its player fluid movement; no copied movement physics. */
public final class LongStrideAdapter implements LocationSpellAdapter {
    private static final Set<ServerPlayer> ACTIVE = Collections.newSetFromMap(new IdentityHashMap<>());

    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer actor)
                || ACTIVE.contains(actor) || Effects.has(actor, () -> EffectRegistry.LONG_STRIDE_MOBILITY.get())) return false;
        var selected = ctx.withTarget(hit).withExecutor(actor);
        int ticks = EffectResources.ticks(ctx.spell().getEffectiveCastTime(ctx.level(), ctx.caster()) * ctx.duration());
        var plan = new CastPlan(ctx.definition().glyphId(), ctx.definition().spellId(), ctx.level(),
                (float) ctx.power(), new CastModifiers(0, 1), ticks);
        var driver = new CastExecution() {
            final MagicData data = new MagicData();
            int age;
            boolean registered;
            public List<ExecutionClaim> claims(CastSession session) { return List.of(ExecutionClaim.channel(actor)); }
            public boolean start(CastSession session) {
                if (!anchor.valid(ctx.world(), session.context()) || !ACTIVE.add(actor)) return false;
                registered = true;
                data.getSyncedData();
                data.initiateCast(ctx.spell(), ctx.level(), ticks, CastSource.NONE, "");
                ctx.spell().onServerPreCast(ctx.world(), ctx.level(), actor, data);
                ctx.spell().onServerCastTick(ctx.world(), ctx.level(), actor, data);
                ctx.spell().getCastStartSound().ifPresent(sound -> ctx.world().playSound(null,
                        actor.blockPosition(), sound, SoundSource.PLAYERS, .7f, 1));
                return true;
            }
            public boolean tick(CastSession session) {
                if (!anchor.valid(ctx.world(), session.context()) || !session.permitted()) return true;
                if (++age % 10 == 0 && !session.activate(() -> true)) return true;
                data.handleCastDuration();
                ctx.spell().onServerCastTick(ctx.world(), ctx.level(), actor, data);
                return false;
            }
            public void close(CastSession session, CastSession.EndReason reason) {
                if (!registered) return;
                ACTIVE.remove(actor);
                ctx.spell().onServerCastComplete(ctx.world(), ctx.level(), actor, data,
                        reason != CastSession.EndReason.COMPLETED && reason != CastSession.EndReason.EXPIRED);
                data.resetAdditionalCastData();
                data.resetCastingState();
                // Native refresh lasts five ticks. Let it expire instead of deleting another cast's effect.
            }
        };
        return CastSessions.start(new CastSession(ctx.world(), selected.context(), plan,
                () -> new CastAim(actor.getEyePosition(), anchor.sample().direction(), actor.getUUID()), driver,
                ignored -> {}).billing(TriggerMana.of(selected.context()), true));
        // The outer effect pays startup; this session pays upkeep only. No cast slowdown: native mobility removes it.
    }
}
