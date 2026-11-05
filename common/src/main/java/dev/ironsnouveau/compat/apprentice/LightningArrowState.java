package dev.ironsnouveau.compat.apprentice;
import net.minecraft.world.phys.Vec3;
public interface LightningArrowState extends LightningProjectileState {
    void ironsNouveau$flight(Vec3 position, Vec3 direction, double speed, double distance);
    void ironsNouveau$scaleSpeed(double multiplier);
}
