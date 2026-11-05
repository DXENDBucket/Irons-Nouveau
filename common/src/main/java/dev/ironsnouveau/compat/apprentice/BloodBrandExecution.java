package dev.ironsnouveau.compat.apprentice;

import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import dev.arsconflux.api.projectile.ArsTrajectory;
import dev.ironsnouveau.casting.*;
import jp.aquafactory.apprenticecodex.spell.bloodbrand.BloodBrand;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.bloodbrand.BloodBrandKunai;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.*;

/** Native kunai retains engraving, death burst, healing and its interaction with Higanbana. */
public final class BloodBrandExecution implements CastExecution {
    private final BloodBrandKunai arrow;
    private ArsTrajectory motion;
    private EntityProjectileSpell carrier;
    public BloodBrandExecution(ServerLevel world, net.minecraft.world.entity.LivingEntity caster) { arrow = new BloodBrandKunai(EntityRegistry.BLOOD_BRAND_KUNAI.get(), world, caster); }
    public CastExecution withTrajectory(EntityProjectileSpell value) {
        carrier = value; motion = new ArsTrajectory(arrow, value); return this;
    }
    public EntityProjectileSpell trajectory() { return carrier; }
    public boolean start(CastSession session) {
        var spell = (BloodBrand) SpellRegistry.getSpell(session.plan().spellId());
        int level = session.plan().spellLevel();
        arrow.setOwner(session.damageOwner());
        arrow.setPos(session.aim().origin());
        arrow.setProjectileVelocity(session.aim().direction());
        arrow.setDamage(spell.getDamage(level, session.caster()));
        arrow.setBurstDamage(spell.getExplodeDamage(level, session.caster()));
        arrow.setBurstRange(spell.getExplodeRange());
        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(session.plan().modifiers().speedMultiplier()));
        dev.arsconflux.api.damage.NativeSpellDamage.bind(arrow, session.context());
        var state = (BloodBrandCarrier) (Object) arrow;
        state.ironsNouveau$casterUuid(session.damageOwner().getUUID());
        state.ironsNouveau$session(session);
        if (motion != null) return motion.start(session.world(), () -> state.ironsNouveau$arsDriven(true),
                hit -> session.activate(() -> { state.ironsNouveau$hit(hit); return true; }));
        return session.world().addFreshEntity(arrow);
    }
    public boolean tick(CastSession session) {
        if (motion == null) return arrow.isRemoved();
        boolean finished = motion.tick(session.world());
        ProjectileUtil.rotateTowardsMovement(arrow, 1);
        return finished;
    }
    public Vec3 incomingDirection() { return motion == null ? arrow.getDeltaMovement() : motion.incomingDirection(); }
    public void close(CastSession session, CastSession.EndReason reason) {
        ((BloodBrandCarrier) (Object) arrow).ironsNouveau$session(null);
        if (motion != null) motion.close(); else arrow.discard();
    }
}
