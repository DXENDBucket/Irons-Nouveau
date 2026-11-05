package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.context.CastContext;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.*;
import dev.ironsnouveau.casting.CastSession;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;

/** Attached to the native brand state, never to the victim's own outgoing attacks. */
public final class BloodBrandBinding {
    private static final String KEY = "irons_nouveau_brand";
    private static final ThreadLocal<Snapshot> CURRENT = new ThreadLocal<>();
    public record Snapshot(CastContext context, SchoolWeights schools) {}
    public interface State {
        Snapshot ironsNouveau$snapshot();
        void ironsNouveau$snapshot(Snapshot snapshot);
    }
    public static Snapshot current() { return CURRENT.get(); }
    public static void during(CastSession session, Runnable action) {
        var previous = CURRENT.get();
        CURRENT.set(new Snapshot(session.context(), SchoolDamage.current()));
        try { action.run(); }
        finally { if (previous == null) CURRENT.remove(); else CURRENT.set(previous); }
    }
    public static void save(State state, CompoundTag tag) {
        var snapshot = state.ironsNouveau$snapshot();
        if (snapshot == null) return;
        var data = new CompoundTag();
        snapshot.schools().shares().forEach((id, weight) -> data.putDouble(id.toString(), weight));
        tag.put(KEY, data);
    }
    public static void load(State state, CompoundTag tag) {
        if (!tag.contains(KEY, 10)) return;
        var data = tag.getCompound(KEY);
        var values = new java.util.HashMap<net.minecraft.resources.ResourceLocation, Double>();
        for (var key : data.getAllKeys()) {
            var id = net.minecraft.resources.ResourceLocation.tryParse(key);
            double value = data.getDouble(key);
            if (id != null && Double.isFinite(value) && value >= 0) values.put(id, value);
        }
        state.ironsNouveau$snapshot(new Snapshot(null, SchoolWeights.of(values)));
    }
    public static void burst(State state, LivingEntity caster, Runnable action) {
        var snapshot = state.ironsNouveau$snapshot();
        if (snapshot == null) { action.run(); return; }
        // Native state already restores the owner's UUID. After reload, no Ars cursor is retained.
        var context = snapshot.context() != null && snapshot.context().damageOwner() == caster
                ? snapshot.context() : CastContext.detached(caster, null, null);
        SpellPower.during(context, snapshot.schools(), () -> NativeSpellDamage.during(context,
                snapshot.schools(), () -> { action.run(); return null; }));
    }
    private BloodBrandBinding() {}
}
