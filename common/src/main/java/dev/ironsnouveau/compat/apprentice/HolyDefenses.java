package dev.ironsnouveau.compat.apprentice;

import java.util.*;
import java.util.function.BooleanSupplier;
import dev.ironsnouveau.compat.apprentice.HolyDefenseAdapter.Kind;
import net.minecraft.world.entity.LivingEntity;

/** Server-only opt-in registry, indexed by actual recipient and defense kind, never by payer. */
public final class HolyDefenses {
    private static final Map<LivingEntity, EnumMap<Kind, HolyDefenseExecution>> ACTIVE = new IdentityHashMap<>();
    public static HolyDefenseExecution get(LivingEntity actor, Kind kind) {
        var entries = ACTIVE.get(actor);
        var value = entries == null ? null : entries.get(kind);
        return value != null && value.present() ? value : null;
    }
    public static boolean occupied(LivingEntity actor, Kind kind) {
        var entries=ACTIVE.get(actor); return entries!=null && entries.containsKey(kind);
    }
    static void put(HolyDefenseExecution value) {
        ACTIVE.computeIfAbsent(value.actor(), e -> new EnumMap<>(Kind.class)).put(value.kind(), value);
    }
    static void remove(HolyDefenseExecution value) {
        var entries = ACTIVE.get(value.actor());
        if (entries != null) { entries.remove(value.kind(), value); if (entries.isEmpty()) ACTIVE.remove(value.actor()); }
    }
    public static HolyDefenseExecution current() {
        return ApprenticeChannelScope.current() instanceof HolyDefenseExecution value ? value : null;
    }
    public static HolyDefenseExecution facing(LivingEntity actor) {
        var current = current();
        if (current != null && current.actor() == actor) return current;
        var entries = ACTIVE.get(actor);
        return entries == null ? null : entries.values().stream().filter(HolyDefenseExecution::active).findFirst().orElse(null);
    }
    public static boolean scoped(LivingEntity actor, BooleanSupplier action) {
        var value = facing(actor); return value == null ? action.getAsBoolean() : value.scoped(action);
    }
    private HolyDefenses() {}
}
