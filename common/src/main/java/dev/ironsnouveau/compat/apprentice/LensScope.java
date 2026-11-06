package dev.ironsnouveau.compat.apprentice;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;
import java.util.function.BooleanSupplier;

/** Validated Ars target replaces only the native crosshair query, never the player's real pose. */
public final class LensScope {
    private static final ThreadLocal<LensExecution> CURRENT = new ThreadLocal<>();
    public static LensExecution current() { return CURRENT.get(); }
    public static boolean call(LensExecution frame, BooleanSupplier action) {
        var old = CURRENT.get(); CURRENT.set(frame);
        try { return ApprenticeChannelScope.call(frame, action); }
        finally { if (old == null) CURRENT.remove(); else CURRENT.set(old); }
    }
    public static HitResult pick(ServerPlayer viewer) {
        var f = CURRENT.get(); return f != null && f.actor() == viewer ? f.validatedPick() : null;
    }
    private LensScope() {}
}
