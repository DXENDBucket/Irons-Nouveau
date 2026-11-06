package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.CastSession;
import dev.ironsnouveau.mixin.ApprenticeDrillAccess;
import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.*;
import jp.aquafactory.apprenticecodex.entity.SummonWeaponEntity;
import jp.aquafactory.apprenticecodex.spell.tinylumberjack.*;
import jp.aquafactory.apprenticecodex.spell.worldflatter.WorldFlatterDrillEntity;
import jp.aquafactory.apprenticecodex.utility.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import java.util.function.Supplier;

/** One billing/target/ownership boundary shared by the native saw, drill and grinding wheel. */
public final class MachineBinding {
    private static final ThreadLocal<MachineBinding> CURRENT = new ThreadLocal<>();
    public final Resolution ctx;
    public final ExecutionAnchor anchor;
    public final MachineKind kind;
    public final SummonWeaponEntity weapon;
    private final CastSession session;
    private final Entity target;
    private final BlockHitResult block;
    private final SchoolWeights schools=SchoolDamage.current();
    private long nextPayment;
    public boolean ending;

    public MachineBinding(Resolution ctx,ExecutionAnchor anchor,MachineKind kind,CastSession session,SummonWeaponEntity weapon,Entity target,BlockHitResult block) {
        this.ctx=ctx;this.anchor=anchor;this.kind=kind;this.session=session;this.weapon=weapon;this.target=target;this.block=block;
        nextPayment=ctx.world().getGameTime()+10;
    }
    public static MachineBinding current() { return CURRENT.get(); }
    public LivingEntity actor() { return anchor.entity()==null?ctx.caster():anchor.entity(); }
    public float yaw() { var d=anchor.sample().direction();return (float)Math.toDegrees(Math.atan2(-d.x,d.z)); }
    public float pitch() { var d=anchor.sample().direction();return (float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())); }
    public Vec3 standby() {
        var pose=anchor.sample();var back=Vec3.directionFromRotation(0,yaw()).scale(-1);var right=new Vec3(back.z,0,-back.x);
        return pose.origin().add(back.scale(kind==MachineKind.SAW?-.4:-.6)).add(right.scale(kind==MachineKind.SAW?.6:.5)).add(0,kind==MachineKind.SAW?-.7:-.8,0);
    }
    public void run(Runnable action) {
        var old=CURRENT.get();CURRENT.set(this);
        try { SpellPower.during(ctx.context(),schools,()->NativeSpellDamage.during(ctx.context(),schools,()->{action.run();return true;})); }
        finally { if(old==null)CURRENT.remove();else CURRENT.set(old); }
    }
    public boolean beforeTick() {
        boolean valid=ctx.caster().isAlive()&&!ctx.caster().isRemoved()&&ctx.caster().level()==ctx.world()
                &&anchor.valid(ctx.world(),ctx.context())&&session.permitted()
                &&loaded(ctx.world(),weapon.blockPosition(),2)
                &&loaded(ctx.world(),BlockPos.containing(weapon.position().add(weapon.getDeltaMovement())),2);
        if(!valid) { if(ending)weapon.discard();else session.finish(CastSession.EndReason.OWNER_GONE);return false; }
        // Native wheel launch and saw fade are already paid, short completion tails.
        if(ending)return true;
        if(!session.active()) { weapon.discard();return false; }
        if(ctx.world().getGameTime()>=nextPayment) {
            if(!session.activate(()->true)) { session.finish(CastSession.EndReason.DENIED);return false; }
            nextPayment=ctx.world().getGameTime()+10;
        }
        if(block!=null&&!loaded(ctx.world(),block.getBlockPos(),2)) { session.finish(CastSession.EndReason.OWNER_GONE);return false; }
        return true;
    }
    public void updateTarget() {
        if(ending||kind==MachineKind.WHEEL)return;
        RaycastTools.TargetResult selected;
        if(target!=null) {
            selected=target.isAlive()&&!target.isRemoved()&&target.level()==ctx.world()&&ctx.world().hasChunkAt(target.blockPosition())
                    &&CombatTools.isValidCombatTarget(target,actor())
                    ?new RaycastTools.TargetResult(RaycastTools.TargetType.LIVING_ENTITY,RaycastTools.getEntityTargetPosition(target),target,null):none();
        } else if(block!=null) {
            selected=breakable(ctx,kind,actor(),block.getBlockPos())
                    ?new RaycastTools.TargetResult(RaycastTools.TargetType.BLOCK,block.getLocation(),null,block.getBlockPos()):none();
        } else {
            if(kind==MachineKind.SAW&&((TinyLumberjackSawEntity)weapon).hasValidLockedCombatTarget(actor())) {
                ((TinyLumberjackSawEntity)weapon).refreshLockedCombatTarget();return;
            }
            double range=kind==MachineKind.SAW?3:((ApprenticeDrillAccess)ctx.spell()).ironsNouveau$range(ctx.level(),ctx.caster());
            var end=anchor.sample().origin().add(anchor.sample().direction().scale(Math.max(8,range)));
            if(!ctx.world().hasChunksAt(BlockPos.containing(anchor.sample().origin()),BlockPos.containing(end))) selected=none();
            else {
                selected=RaycastTools.raycast(actor(),anchor.sample().direction(),8,range,.5,e->CombatTools.isValidCombatTarget(e,actor()));
                if(selected.hitType()==RaycastTools.TargetType.BLOCK && (selected.hitBlock()==null||!breakable(ctx,kind,actor(),selected.hitBlock())))selected=none();
            }
        }
        if(weapon instanceof TinyLumberjackSawEntity saw)saw.updateOwnerTarget(selected);
        else ((WorldFlatterDrillEntity)weapon).updateOwnerTarget(ctx.world(),selected);
    }
    private RaycastTools.TargetResult none() { return new RaycastTools.TargetResult(RaycastTools.TargetType.NONE,anchor.sample().origin(),null,null); }
    public static boolean loaded(ServerLevel world,BlockPos pos,int radius) {
        if(world.isOutsideBuildHeight(pos)||!world.getWorldBorder().isWithinBounds(pos))return false;
        return world.hasChunksAt(pos.offset(-radius,0,-radius),pos.offset(radius,0,radius));
    }
    public static boolean breakable(Resolution ctx,MachineKind kind,LivingEntity actor,BlockPos pos) {
        if(!(actor instanceof ServerPlayer player)||!loaded(ctx.world(),pos,2)||!ctx.world().mayInteract(player,pos))return false;
        var state=ctx.world().getBlockState(pos);
        return kind==MachineKind.SAW?TinyLumberjackBlockClassifier.isLog(state)&&state.getDestroySpeed(ctx.world(),pos)>=0
                :WorldFlatterDrillEntity.canBreakTarget(ctx.world(),actor,pos,state,state);
    }
    public static boolean protects(Entity target) {
        var binding=current();
        // Native released wheels may hit their own caster; preserve that native policy.
        return binding!=null && target!=binding.ctx.caster() && dev.arsconflux.api.targeting.Allies.areAllies(binding.ctx.caster(),target);
    }
    /** Redirect native utility rays, without changing the actor or borrowing their Iron cast state. */
    public <T> T eyeRay(Entity source,Supplier<T> original,Supplier<T> redirected) {
        if(source!=actor())return original.get();
        var old=weapon.position();float yaw=weapon.getYRot(),pitch=weapon.getXRot();var pose=anchor.sample();
        ApprenticeAnchors.place(weapon,pose.origin().add(0,-weapon.getEyeHeight(),0),pose.direction());
        try{return redirected.get();}finally{weapon.setPos(old);weapon.setYRot(yaw);weapon.setXRot(pitch);}
    }
}
