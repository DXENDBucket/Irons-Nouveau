package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.*;
import dev.arsconflux.api.execution.ExecutionClaim;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.spell.otherworldlens.OtherworldLens;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
import java.util.List;

/** Native window/session lifecycle, with a private cast state and tokenized client visibility lease. */
public final class LensExecution implements CastExecution, ApprenticeChannelScope.Frame {
    private final Resolution ctx;
    private final ServerPlayer viewer;
    private final BlockHitResult target;
    private final int duration;
    private final MagicData data = new MagicData();
    private final OtherworldLens.OtherworldLensCastData castData = new OtherworldLens.OtherworldLensCastData();
    private boolean started, stopped;
    private int age;
    public LensExecution(Resolution ctx, ServerPlayer viewer, BlockHitResult target, int duration) {
        this.ctx = ctx; this.viewer = viewer; this.target = target; this.duration = duration;
    }
    public boolean prepare() {
        castData.setTarget(target.getBlockPos(), target.getDirection(), target.getLocation(), target.getBlockPos().relative(target.getDirection()), target.getDirection().getOpposite());
        data.getSyncedData(); data.initiateCast(ctx.spell(), ctx.level(), duration, CastSource.NONE, ""); data.setAdditionalCastData(castData);
        return LensScope.call(this, () -> ApprenticeLensSafetyAccess.ironsNouveau$validate(ctx.world(), viewer, castData, ApprenticeLensAccess.ironsNouveau$range()).isPresent());
    }
    private boolean scoped(java.util.function.BooleanSupplier action) { return LensScope.call(this, action); }
    public List<ExecutionClaim> claims(CastSession session) { return List.of(ExecutionClaim.channel(viewer)); }
    public boolean start(CastSession session) {
        started = true;
        scoped(() -> { ctx.spell().onServerPreCast(ctx.world(), ctx.level(), viewer, data); return true; });
        if (((ApprenticeLensDataAccess) (Object) castData).ironsNouveau$sessionId() == null) return false;
        scoped(() -> { ctx.spell().onServerCastTick(ctx.world(), ctx.level(), viewer, data); return true; });
        if (stopped) return false;
        MovementRestrictions.begin(viewer, session.id(), duration);
        sync(session, duration); return true;
    }
    public boolean tick(CastSession session) {
        if (stopped || !viewer.isAlive() || viewer.isRemoved() || viewer.level() != ctx.world()
                || !session.permitted() || !dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(), viewer)
                || !ctx.world().hasChunkAt(target.getBlockPos()) || !ctx.world().hasChunkAt(target.getBlockPos().relative(target.getDirection()))) return true;
        ++age; data.handleCastDuration();
        // Validate before requesting another pulse payment; an invalid window must not consume Mana.
        scoped(() -> { ctx.spell().onServerCastTick(ctx.world(), ctx.level(), viewer, data); return true; });
        if (stopped) return true;
        if (age % 10 == 0 && !session.activate(() -> true)) return true;
        if (age % 20 == 0) sync(session, Math.max(0, duration - age));
        return age >= duration;
    }
    private void sync(CastSession session, int remaining) {
        if (!dev.ironsnouveau.platform.Casters.isFake(viewer) && !viewer.hasDisconnected())
            dev.ironsnouveau.platform.ClientPackets.lens(viewer, new dev.ironsnouveau.network.LensStatePayload(session.id(), viewer.getId(), ctx.world().dimension().location(), remaining));
    }
    public void close(CastSession session, CastSession.EndReason reason) {
        MovementRestrictions.end(viewer, session.id());
        try {
            if (started) scoped(() -> { ctx.spell().onServerCastComplete(ctx.world(), ctx.level(), viewer, data,
                    reason != CastSession.EndReason.COMPLETED && reason != CastSession.EndReason.EXPIRED); return true; });
        } finally { sync(session, 0); data.resetAdditionalCastData(); data.resetCastingState(); }
    }
    public BlockHitResult target() { return target; }
    public HitResult validatedPick() {
        var start=viewer.getEyePosition();var delta=target.getLocation().subtract(start);double range=ApprenticeLensAccess.ironsNouveau$range()+.25;
        if(!Double.isFinite(delta.lengthSqr())||delta.lengthSqr()>range*range||delta.lengthSqr()<1e-8
                ||!ctx.world().hasChunksAt(net.minecraft.core.BlockPos.containing(start),target.getBlockPos())||!ctx.world().hasChunkAt(target.getBlockPos().relative(target.getDirection())))
            return BlockHitResult.miss(start,target.getDirection(),target.getBlockPos());
        return ctx.world().clip(new net.minecraft.world.level.ClipContext(start,target.getLocation().add(delta.normalize().scale(.05)),
                net.minecraft.world.level.ClipContext.Block.OUTLINE,net.minecraft.world.level.ClipContext.Fluid.NONE,viewer));
    }
    public Resolution resolution() { return ctx; }
    public MagicData data() { return data; }
    public LivingEntity actor() { return viewer; }
    public Vec3 eyes() { return viewer.getEyePosition(); }
    public Vec3 direction() { return viewer.getLookAngle(); }
    public int elapsed() { return age; }
    public boolean repair() { return false; }
    public boolean charge() { return false; }
    public boolean ray() { return false; }
    public boolean atPosition() { return false; }
    public void cancel() { stopped = true; }
    public ManaChargePools.Kind restorePool() { return ManaChargePools.Kind.UNSUPPORTED; }
}
