package dev.ironsnouveau.compat.apprentice;

import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;

/** Supply Ars' selected point to the native four-block ground probe. */
public final class MachinePlacement {
    private static final ThreadLocal<Vec3> CURRENT = new ThreadLocal<>();
    public static Vec3 current() { return CURRENT.get(); }
    public static <T> T at(Vec3 point, Supplier<T> action) {
        var old = CURRENT.get(); CURRENT.set(point);
        try { return action.get(); }
        finally { if (old == null) CURRENT.remove(); else CURRENT.set(old); }
    }
    private MachinePlacement() { }
}
