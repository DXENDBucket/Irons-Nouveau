package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.arsconflux.api.projectile.ImpactTriggers;
import dev.ironsnouveau.compat.apprentice.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.bloodyarrow.BloodyArrowEntity", remap=false)
public abstract class ApprenticeBloodyArrowBehaviorMixin extends Projectile implements BloodyArrowState {
    protected ApprenticeBloodyArrowBehaviorMixin(EntityType<? extends Projectile> type, Level level) { super(type, level); }
    @Invoker("spawnTrail") public abstract void ironsNouveau$trail(Vec3 start, Vec3 end);
    public void ironsNouveau$hit(HitResult hit) { super.onHit(hit); }
    public com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell confluxTrajectory() {
        var session = ironsNouveau$session();
        return session != null && session.execution() instanceof BloodyArrowExecution flight ? flight.trajectory() : null;
    }
    @WrapMethod(method={"tick", "m_8119_"}, remap=false)
    private void ironsNouveau$tick(Operation<Void> original) {
        if (ironsNouveau$arsDriven()) {
            super.tick();
            if (level().isClientSide) {
                var start = position();
                setPos(start.add(getDeltaMovement()));
                ironsNouveau$trail(start, position());
                ProjectileUtil.rotateTowardsMovement(this, 1);
            }
            return;
        }
        var session = ironsNouveau$session();
        if (session == null) { original.call(); return; }
        if (!session.activate(() -> { original.call(); return true; })) discard();
    }
    @WrapMethod(method={"onHitEntity", "m_5790_"}, remap=false)
    private void ironsNouveau$entity(EntityHitResult hit, Operation<Void> original) {
        var session = ironsNouveau$session();
        if (session == null) { original.call(hit); return; }
        if (!session.permitted() || dev.arsconflux.api.targeting.Allies.areAllies(session.caster(), hit.getEntity())) return;
        boolean applied = ImpactTriggers.resolve(hit, ImpactTriggers.Policy.ENTITY_DAMAGE, () -> original.call(hit));
        if (applied) session.impact(hit);
    }
    @WrapMethod(method={"onHitBlock", "m_8060_"}, remap=false)
    private void ironsNouveau$block(BlockHitResult hit, Operation<Void> original) {
        original.call(hit);
        var session = ironsNouveau$session();
        if (session != null) session.impact(hit);
    }
}
