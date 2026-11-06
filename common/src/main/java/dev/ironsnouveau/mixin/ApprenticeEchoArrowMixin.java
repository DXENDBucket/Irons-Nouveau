package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.arsconflux.api.projectile.ImpactTriggers;
import dev.arsconflux.api.targeting.Allies;
import dev.ironsnouveau.casting.CastSession;
import dev.ironsnouveau.compat.apprentice.*;
import jp.aquafactory.apprenticecodex.spell.echoarrow.EchoArrowEntity;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.echoarrow.EchoArrowEntity", remap = false)
public abstract class ApprenticeEchoArrowMixin extends Projectile implements EchoArrowState {
    @Unique private CastSession ironsNouveau$session;
    @Unique private boolean ironsNouveau$driven;
    protected ApprenticeEchoArrowMixin(EntityType<? extends Projectile> type, Level level) { super(type, level); }
    public CastSession ironsNouveau$session() { return ironsNouveau$session; }
    public void ironsNouveau$session(CastSession session) { ironsNouveau$session = session; }
    public boolean ironsNouveau$arsDriven() { return ironsNouveau$driven; }
    public void ironsNouveau$arsDriven(boolean driven) { ironsNouveau$driven = driven; }

    @WrapMethod(method = {"tick", "m_8119_"}, remap = false)
    private void ironsNouveau$tick(Operation<Void> original) {
        var session = ironsNouveau$session;
        if (level().isClientSide || session == null) { original.call(); return; }
        if (!session.active() || !session.permitted()) { discard(); return; }
        if (ironsNouveau$driven) { super.tick(); return; }
        EchoArrowExecution.run(session, this, () -> original.call());
    }
    @WrapMethod(method = {"canHitEntity", "m_5603_"}, remap = false)
    private boolean ironsNouveau$target(Entity target, Operation<Boolean> original) {
        return (ironsNouveau$session == null || !Allies.areAllies(ironsNouveau$session.caster(), target)) && original.call(target);
    }
    @WrapMethod(method = {"onHitEntity", "m_5790_"}, remap = false)
    private void ironsNouveau$entity(EntityHitResult hit, Operation<Void> original) {
        ironsNouveau$impact(hit, () -> original.call(hit));
    }
    @WrapMethod(method = {"onHitBlock", "m_8060_"}, remap = false)
    private void ironsNouveau$block(BlockHitResult hit, Operation<Void> original) {
        ironsNouveau$impact(hit, () -> original.call(hit));
    }
    @Unique private void ironsNouveau$impact(HitResult hit, Runnable original) {
        var session = ironsNouveau$session;
        if (session == null) { original.run(); return; }
        if (isRemoved()) return;
        if (!session.permitted()) { discard(); return; }
        if (hit instanceof EntityHitResult e && Allies.areAllies(session.caster(), e.getEntity())) return;
        boolean success = ImpactTriggers.resolve(hit, ImpactTriggers.Policy.ENTITY_DAMAGE,
                () -> EchoArrowExecution.run(session, this, original));
        if (success && session.execution() instanceof EchoArrowExecution execution)
            execution.impact(session, (EchoArrowEntity) (Object) this, hit);
    }
}
