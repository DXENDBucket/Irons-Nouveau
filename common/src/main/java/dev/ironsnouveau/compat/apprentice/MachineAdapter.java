package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeWheelAccess;
import dev.arsconflux.api.execution.ExecutionAnchor;
import jp.aquafactory.apprenticecodex.utility.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;

public final class MachineAdapter implements LocationSpellAdapter {
    private final MachineKind kind;
    public MachineAdapter(MachineKind kind) { this.kind = kind; }

    public boolean applyAt(Resolution raw, HitResult hit) {
        var ctx = raw.withTarget(hit);
        ExecutionAnchor anchor;
        Entity target = null;
        BlockHitResult block = null;
        if (hit instanceof EntityHitResult selected) {
            if (selected.getEntity() instanceof LivingEntity actor && ExecutionAnchor.mayExecute(ctx.context(), actor)) {
                anchor = ExecutionAnchor.entity(actor, ExecutionAnchor.Basis.EYES, Vec3.ZERO);
            } else {
                target = selected.getEntity();
                if (!target.isAlive() || dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),target)
                        || !CombatTools.isValidCombatTarget(target,ctx.damageOwner())) return false;
                anchor = ExecutionAnchor.entity(ctx.caster(), ExecutionAnchor.Basis.EYES, Vec3.ZERO);
            }
        } else if (hit instanceof BlockHitResult selected && hit.getType() == HitResult.Type.BLOCK) {
            block = selected;
            if (kind != MachineKind.WHEEL && !(ctx.caster() instanceof ServerPlayer)) return false;
            anchor = kind == MachineKind.WHEEL ? ApprenticeAnchors.beneficial(ctx,hit)
                    : ExecutionAnchor.entity(ctx.caster(), ExecutionAnchor.Basis.EYES,Vec3.ZERO);
        } else return false;
        if (anchor == null || !anchor.valid(ctx.world(),ctx.context())) return false;
        if (target != null && (target.level()!=ctx.world() || !ctx.world().hasChunkAt(target.blockPosition()))) return false;
        if (block != null && !MachineBinding.loaded(ctx.world(),block.getBlockPos(),2)) return false;
        var actor = anchor.entity() == null ? ctx.caster() : anchor.entity();
        Vec3 ground = null;
        if (kind == MachineKind.WHEEL) {
            Vec3 base;
            if (block != null) {
                var face=block.getDirection();base=block.getBlockPos().getCenter().add(face.getStepX()*.6,face.getStepY()*.6,face.getStepZ()*.6);
            } else if (target != null) base = target.position();
            else {
                var pose=anchor.sample();var end=pose.origin().add(pose.direction().scale(8));
                if (!ctx.world().hasChunksAt(BlockPos.containing(pose.origin()),BlockPos.containing(end))) return false;
                var ray = RaycastTools.raycast(actor,pose.direction(),8,8,.6,e->e!=actor);
                if (ray.hitType()==RaycastTools.TargetType.BLOCK && ray.hitBlock()!=null) {
                    var center=ray.hitBlock().getCenter();var offset=ray.hitPosition().subtract(center);
                    var face=net.minecraft.core.Direction.getNearest(offset.x,offset.y,offset.z);
                    base=center.add(face.getStepX()*.6,face.getStepY()*.6,face.getStepZ()*.6);
                } else base=ray.hitPosition();
            }
            if (!MachineBinding.loaded(ctx.world(),BlockPos.containing(base),2)) return false;
            ground=MachinePlacement.at(base,()->((ApprenticeWheelAccess)ctx.spell()).ironsNouveau$ground(ctx.world(),actor)).orElse(null);
            if (ground==null || !MachineBinding.loaded(ctx.world(),BlockPos.containing(ground),2)
                    || !MachineBinding.loaded(ctx.world(),BlockPos.containing(ground.add(0,4,0)),2)) return false;
        } else if (block != null && !MachineBinding.breakable(ctx,kind,actor,block.getBlockPos())) return false;
        int ticks=EffectResources.ticks(ctx.spell().getCastTime(ctx.level())*ctx.duration());
        var frame=ctx.context().withExecutor(anchor.entity());
        var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),ticks);
        var execution=new MachineExecution(new Resolution(ctx.world(),frame,ctx.spell(),ctx.definition(),ctx.stats()),anchor,kind,target,block,ground,ticks);
        return CastSessions.start(new CastSession(ctx.world(),frame,plan,()->{
            var pose=anchor.sample();return new CastAim(pose.origin(),pose.direction(),anchor.entity()==null?null:anchor.entity().getUUID());
        },execution,ignored->{}).billing(TriggerMana.of(frame),true));
    }
}
