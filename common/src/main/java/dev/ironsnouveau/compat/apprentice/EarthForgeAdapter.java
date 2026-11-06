package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.AugmentScaling;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.ApprenticeEarthAccess;
import jp.aquafactory.apprenticecodex.spell.earthforge.EarthForgeJob;
import jp.aquafactory.apprenticecodex.spell.earthforge.EarthForgeJobManager;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Native plane selection and paced dirt placement, with a real player for placement permissions. */
public final class EarthForgeAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        if (!(ctx.caster() instanceof ServerPlayer player)) return false;
        var access = (ApprenticeEarthAccess) ctx.spell();
        if (hit instanceof EntityHitResult selected) {
            if (selected.getEntity() != player) return false;
            var eye = player.getEyePosition();
            hit = ctx.world().clip(new ClipContext(eye, eye.add(player.getViewVector(1).scale(access.ironsNouveau$range(ctx.level(), player))),
                    ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        }
        if (!(hit instanceof BlockHitResult block) || hit.getType() != HitResult.Type.BLOCK || !available(ctx, block.getBlockPos())) return false;
        var center = access.ironsNouveau$center(ctx.world(), block.getBlockPos(), block.getDirection());
        int radius = player.isShiftKeyDown() ? 1 : access.ironsNouveau$radius(ctx.level(), player)
                + (int) AugmentScaling.radius(ctx.stats().getAoeMultiplier());
        int span = Math.max(0, radius - 1);
        // Check the entire native search plane before it can read an unloaded chunk.
        for (int a = -span; a <= span; ++a) for (int b = -span; b <= span; ++b) {
            BlockPos pos = switch (block.getDirection().getAxis()) {
                case X -> center.offset(0, a, b);
                case Y -> center.offset(a, 0, b);
                case Z -> center.offset(a, b, 0);
            };
            if (!available(ctx, pos)) return false;
        }
        var positions = access.ironsNouveau$positions(ctx.world(), center, block.getDirection(), radius).stream()
                .filter(pos -> ctx.world().mayInteract(player, pos) && player.mayUseItemAt(pos, block.getDirection(), player.getMainHandItem())).toList();
        if (positions.isEmpty()) return false;
        var job = new EarthForgeJob(player, center, positions, block.getDirection(), ctx.world().getGameTime());
        ((EarthForgeWork) job).ironsNouveau$managed();
        EarthForgeJobManager.submit(ctx.world(), job);
        return true;
    }

    private static boolean available(Resolution ctx, BlockPos pos) {
        return ctx.world().hasChunkAt(pos) && !ctx.world().isOutsideBuildHeight(pos) && ctx.world().getWorldBorder().isWithinBounds(pos);
    }
}
