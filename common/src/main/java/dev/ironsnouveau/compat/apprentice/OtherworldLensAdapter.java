package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeLensAccess;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

public final class OtherworldLensAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        ServerPlayer viewer; BlockHitResult block;
        double range = ApprenticeLensAccess.ironsNouveau$range();
        if (hit instanceof BlockHitResult selected && hit.getType() == HitResult.Type.BLOCK && ctx.caster() instanceof ServerPlayer player) {
            viewer = player;
            // Ars may have selected a different direction. Still enforce the native reach, exact face and unobstructed line.
            var eyes = player.getEyePosition(); var to = selected.getLocation().subtract(eyes);
            if (!Double.isFinite(to.lengthSqr()) || to.lengthSqr() > (range + .25) * (range + .25) || to.lengthSqr() < 1e-8
                    || !ctx.world().hasChunkAt(selected.getBlockPos()) || !ctx.world().hasChunkAt(selected.getBlockPos().relative(selected.getDirection()))) return false;
            var traced = ctx.world().clip(new ClipContext(eyes, selected.getLocation().add(to.normalize().scale(.05)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, player));
            if (traced.getType() != HitResult.Type.BLOCK || !traced.getBlockPos().equals(selected.getBlockPos())
                    || traced.getDirection() != selected.getDirection() || traced.getLocation().distanceToSqr(selected.getLocation()) > .0625) return false;
            block = selected;
        } else {
            var anchor = ApprenticeAnchors.beneficial(ctx, hit);
            if (anchor == null || !(anchor.entity() instanceof ServerPlayer player)) return false;
            viewer = player;
            if (!(viewer.pick(range + .25, 1, false) instanceof BlockHitResult selected) || selected.getType() != HitResult.Type.BLOCK) return false;
            block = selected;
        }
        var place = block.getBlockPos().relative(block.getDirection());
        if (!ctx.world().hasChunkAt(block.getBlockPos()) || !ctx.world().hasChunkAt(place) || !ctx.world().getWorldBorder().isWithinBounds(place)
                || !ctx.world().mayInteract(viewer, place) || !viewer.mayUseItemAt(place, block.getDirection(), viewer.getMainHandItem())) return false;
        var frame = ctx.withTarget(hit).withExecutor(viewer);
        int ticks = EffectResources.ticks(ctx.spell().getCastTime(ctx.level()) * ctx.duration());
        var driver = new LensExecution(frame, viewer, block, ticks);
        if (!driver.prepare()) return false;
        var plan = new CastPlan(ctx.definition().glyphId(), ctx.definition().spellId(), ctx.level(), (float) ctx.power(), new CastModifiers(0, 1), ticks);
        return CastSessions.start(new CastSession(ctx.world(), frame.context(), plan, () -> new CastAim(viewer.getEyePosition(), viewer.getLookAngle(), viewer.getUUID()), driver, ignored -> {})
                .billing(TriggerMana.of(frame.context()), true));
    }
}
