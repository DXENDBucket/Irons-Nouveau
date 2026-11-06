package dev.ironsnouveau.compat.apprentice;

/** Native excessive-noise cancellation stops this session, without cancelling an unrelated Iron cast. */
public final class TreasureScanScope implements AutoCloseable {
    private static final ThreadLocal<TreasureScanScope> CURRENT = new ThreadLocal<>();
    private final TreasureScanScope previous;
    public boolean cancelled;
    public TreasureScanScope() { previous = CURRENT.get(); CURRENT.set(this); }
    public static TreasureScanScope current() { return CURRENT.get(); }
    public void close() { if (previous == null) CURRENT.remove(); else CURRENT.set(previous); }
}
