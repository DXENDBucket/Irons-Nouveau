package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.arsconflux.api.execution.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;

/** Native loaded-chunk scan, Lootr filtering and distance messages on a billed Conflux channel. */
public final class TreasureDivinationAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution raw, HitResult hit) {
        if (!(raw.caster() instanceof ServerPlayer player) || !(hit instanceof EntityHitResult selected) || selected.getEntity() != player) return false;
        var ctx = raw.withTarget(hit);
        int ticks = EffectResources.ticks(ctx.spell().getCastTime(ctx.level()) * ctx.duration());
        var plan = new CastPlan(ctx.definition().glyphId(), ctx.definition().spellId(), ctx.level(), (float)ctx.power(), new CastModifiers(0, 1), ticks);
        var driver = new CastExecution() {
            int age;
            public java.util.List<ExecutionClaim> claims(CastSession session) { return java.util.List.of(ExecutionClaim.channel(player)); }
            public boolean start(CastSession session) {
                ctx.spell().getCastStartSound().ifPresent(sound -> ctx.world().playSound(null, player.blockPosition(), sound, net.minecraft.sounds.SoundSource.PLAYERS, .7f, 1));
                return true;
            }
            public boolean tick(CastSession session) {
                if (!session.permitted() || !player.isAlive() || player.isRemoved() || player.level() != ctx.world()) return true;
                if (age > 0 && age % 10 == 0 && !session.activate(() -> true)) return true;
                ++age;
                ((dev.ironsnouveau.mixin.ApprenticeTreasureAccess)ctx.spell()).ironsNouveau$mobility(player);
                if (age % 20 != 0) return false;
                try (var scope = new TreasureScanScope()) {
                    ctx.spell().onServerCastTick(ctx.world(), ctx.level(), player, null);
                    return scope.cancelled;
                }
            }
            public void close(CastSession session, CastSession.EndReason reason) { }
        };
        return CastSessions.start(new CastSession(ctx.world(), ctx.context(), plan,
                () -> new CastAim(player.getEyePosition(), player.getViewVector(1), player.getUUID()), driver, ignored -> {})
                .billing(TriggerMana.of(ctx.context()), true));
    }
}
