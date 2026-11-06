package dev.ironsnouveau.compat.apprentice;

import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import dev.arsconflux.api.damage.NativeSpellDamage;
import dev.arsconflux.api.projectile.ArsTrajectory;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeEchoArrowAccess;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.echoarrow.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import java.util.*;

/** Keep the continuation alive until both native emitter and all of its arrows have ended. */
public final class EchoArrowExecution implements CastExecution {
    private final EchoArrowEntity initial;
    private final EchoArrowCoreEntity core;
    private final Set<EchoArrowEntity> arrows = Collections.newSetFromMap(new IdentityHashMap<>());
    private EntityProjectileSpell carrier;
    private ArsTrajectory motion;
    private boolean motionDone;
    private Vec3 impactDirection;

    public EchoArrowExecution(ServerLevel world) {
        initial = new EchoArrowEntity(EntityRegistry.ECHO_ARROW.get(), world);
        core = new EchoArrowCoreEntity(EntityRegistry.ECHO_ARROW_CORE.get(), world);
    }
    public CastExecution withTrajectory(EntityProjectileSpell carrier) { this.carrier = carrier; motion = new ArsTrajectory(initial, carrier); return this; }
    public EntityProjectileSpell trajectory() { return carrier; }
    public boolean start(CastSession session) {
        var values = (ApprenticeEchoArrowAccess) SpellRegistry.getSpell(session.plan().spellId());
        float damage = values.ironsNouveau$damage();
        var aim = session.aim();
        core.configure(session.damageOwner(), aim.origin(), damage, values.ironsNouveau$count(session.plan().spellLevel(), session.caster()), initial);
        initial.launch(session.damageOwner(), aim.origin(), aim.direction(), damage, true,
                EchoArrowEntity.SPEED * session.plan().modifiers().speedMultiplier(), core);
        attach(initial, session);
        ((EchoCoreState) (Object) core).ironsNouveau$session(session);
        NativeSpellDamage.bind(core, session.context());
        if (!session.world().addFreshEntity(core)) return false;
        return motion == null ? session.world().addFreshEntity(initial)
                : motion.start(session.world(), () -> ((EchoArrowState) (Object) initial).ironsNouveau$arsDriven(true),
                        hit -> session.activate(() -> { ((EchoArrowState) (Object) initial).ironsNouveau$hit(hit); return true; }));
    }
    public void attach(EchoArrowEntity arrow, CastSession session) {
        ((EchoArrowState) (Object) arrow).ironsNouveau$session(session);
        NativeSpellDamage.bind(arrow, session.context());
        arrows.add(arrow);
    }
    public boolean tick(CastSession session) {
        if (motion != null && !motionDone) {
            motionDone = motion.tick(session.world());
            if (motionDone) motion.close();
        }
        arrows.removeIf(net.minecraft.world.entity.Entity::isRemoved);
        return core.isRemoved() && arrows.isEmpty();
    }
    public Vec3 incomingDirection() { return impactDirection != null ? impactDirection : motion == null ? initial.getDeltaMovement() : motion.incomingDirection(); }
    public void impact(CastSession session, EchoArrowEntity arrow, net.minecraft.world.phys.HitResult hit) {
        var previous = impactDirection;
        impactDirection = arrow.getDeltaMovement().normalize();
        try { session.impact(hit); } finally { impactDirection = previous; }
    }
    /** Delayed native arrows are prepaid parts of one volley, rather than new native casts. */
    public static void run(CastSession session, net.minecraft.world.entity.Entity payload, Runnable action) {
        dev.arsconflux.api.damage.SpellPower.tick(payload, () -> dev.arsconflux.api.context.CastContexts.scoped(session.context(), () ->
                NativeSpellDamage.during(session.context(), dev.arsconflux.api.school.SchoolDamage.profile(payload), () -> { action.run(); return null; })));
    }
    public void close(CastSession session, CastSession.EndReason reason) {
        ((EchoCoreState) (Object) core).ironsNouveau$session(null);
        core.discard();
        for (var arrow : arrows) { ((EchoArrowState) (Object) arrow).ironsNouveau$session(null); arrow.discard(); }
        arrows.clear();
        if (motion != null && !motionDone) motion.close();
    }
}
