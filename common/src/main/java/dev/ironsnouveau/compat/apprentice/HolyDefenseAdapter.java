package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import net.minecraft.world.phys.*;

/** A defensive stance needs a real recipient; a location is not silently replaced by the payer. */
public final class HolyDefenseAdapter implements LocationSpellAdapter {
    public enum Kind { PHALANX, FIELD, MYSTIC }
    private final Kind kind;
    public HolyDefenseAdapter(Kind kind) { this.kind = kind; }
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ExecutionAnchor.beneficial(ctx.withTarget(hit).context(), ExecutionAnchor.Basis.EYES, Vec3.ZERO);
        if (anchor == null || anchor.entity() == null || !anchor.valid(ctx.world(), ctx.context())) return false;
        var selected = ctx.withTarget(hit).withExecutor(anchor.entity());
        int ticks = EffectResources.ticks(ctx.spell().getEffectiveCastTime(ctx.level(), ctx.caster()) * ctx.duration());
        var driver = new HolyDefenseExecution(selected, anchor, kind, ticks);
        if (!driver.prepare()) return false;
        var plan = new CastPlan(ctx.definition().glyphId(), ctx.definition().spellId(), ctx.level(), (float)ctx.power(), new CastModifiers(0, 1), ticks);
        return CastSessions.start(new CastSession(ctx.world(), selected.context(), plan,
                () -> new CastAim(anchor.sample().origin(), anchor.sample().direction(), anchor.entity().getUUID()), driver, ignored -> {})
                .billing(TriggerMana.of(selected.context()), true));
    }
}
