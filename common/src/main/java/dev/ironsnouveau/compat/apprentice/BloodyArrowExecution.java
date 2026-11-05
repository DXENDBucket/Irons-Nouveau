package dev.ironsnouveau.compat.apprentice;

import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import dev.arsconflux.api.projectile.ArsTrajectory;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeBloodyArrowAccess;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.bloodyarrow.BloodyArrowEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.phys.*;

/** Native hit handling retains kill bonuses, healing orbs, ownership and native visual assets. */
public final class BloodyArrowExecution implements CastExecution {
    private final BloodyArrowEntity arrow;
    private ArsTrajectory motion;
    private EntityProjectileSpell carrier;
    public BloodyArrowExecution(ServerLevel world) { arrow = new BloodyArrowEntity(EntityRegistry.BLOODY_ARROW.get(), world); }
    public CastExecution withTrajectory(EntityProjectileSpell value) {
        carrier = value; motion = new ArsTrajectory(arrow, value); return this;
    }
    public EntityProjectileSpell trajectory() { return carrier; }
    public boolean start(CastSession session) {
        var spell = (ApprenticeBloodyArrowAccess) SpellRegistry.getSpell(session.plan().spellId());
        int level = session.plan().spellLevel();
        arrow.launch(session.damageOwner(), session.aim().origin(), session.aim().direction(),
                spell.ironsNouveau$damage(level, session.caster()), spell.ironsNouveau$orbs(level),
                spell.ironsNouveau$healing(level, session.caster()));
        arrow.setDeltaMovement(arrow.getDeltaMovement().scale(session.plan().modifiers().speedMultiplier()));
        dev.arsconflux.api.damage.NativeSpellDamage.bind(arrow, session.context());
        var state = (BloodyArrowState) (Object) arrow;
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
        ((BloodyArrowState) (Object) arrow).ironsNouveau$session(null);
        if (motion != null) motion.close(); else arrow.discard();
    }
}
