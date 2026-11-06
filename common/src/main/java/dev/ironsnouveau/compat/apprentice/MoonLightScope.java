package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.arsconflux.api.school.*;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;

/** Scope only native Moon Light geometry; the owner and the real caster are never substituted. */
public final class MoonLightScope {
    private static final ThreadLocal<MoonLightScope> CURRENT = new ThreadLocal<>();
    public final Resolution ctx;
    public final ExecutionAnchor anchor;
    private final SchoolWeights schools = SchoolDamage.current();
    public MoonLightScope(Resolution ctx, ExecutionAnchor anchor) { this.ctx = ctx; this.anchor = anchor; }
    public static MoonLightScope current() { return CURRENT.get(); }
    public Vec3 direction() { return anchor.sample().direction(); }
    public float yaw() { var d = direction(); return (float) Math.toDegrees(Math.atan2(-d.x, d.z)); }
    public float pitch() { var d = direction(); return (float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())); }
    public Vec3 standby() { return anchor.entity() == null ? anchor.sample().origin() : anchor.sample().origin().add(0, -.75, 0); }
    public Vec3 cutBase() {
        // Entity cuts retain the native forward offset; a position-triggered cut starts at its selected point.
        return anchor.entity() == null ? anchor.sample().origin().subtract(direction().scale(2.02f)) : anchor.entity().position();
    }
    public <T> T run(Supplier<T> action) {
        var previous = CURRENT.get(); CURRENT.set(this);
        try { return SpellPower.during(ctx.context(), schools, () -> NativeSpellDamage.during(ctx.context(), schools, action)); }
        finally { if (previous == null) CURRENT.remove(); else CURRENT.set(previous); }
    }
    public void bind(Entity payload, boolean fixed) {
        var origin = fixed ? ExecutionAnchor.position(payload.position(), payload.getLookAngle()) : anchor;
        CelestialOrigin.bind(payload, ctx, origin);
        NativeSpellDamage.bind(payload, ctx.context(), schools);
    }
    public void nativeChildren(Runnable action) {
        run(() -> EffectResources.paidChildren(ctx, 30, () -> { action.run(); return true; }));
    }
}
