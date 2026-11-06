package dev.ironsnouveau.compat.apprentice;

/** Captures native job submission and adds Ars area scaling only during this activation. */
public final class HarvestMoonScope implements AutoCloseable {
    private static final ThreadLocal<HarvestMoonScope> CURRENT = new ThreadLocal<>();
    private final HarvestMoonScope previous;
    public final double extraRange;
    public boolean submitted;

    public HarvestMoonScope(double extraRange) {
        this.extraRange = extraRange;
        previous = CURRENT.get();
        CURRENT.set(this);
    }
    public static HarvestMoonScope current() { return CURRENT.get(); }
    public void close() { if (previous == null) CURRENT.remove(); else CURRENT.set(previous); }
}
