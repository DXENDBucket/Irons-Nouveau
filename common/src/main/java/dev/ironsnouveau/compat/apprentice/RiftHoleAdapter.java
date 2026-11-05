package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import jp.aquafactory.apprenticecodex.config.ApprenticeCodexServerConfig;
import jp.aquafactory.apprenticecodex.registry.BlockRegistry;
import jp.aquafactory.apprenticecodex.spell.rifthole.*;
import jp.aquafactory.apprenticecodex.utility.BlockTools;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.*;
import java.util.UUID;

/** A single temporary tunnel, using native block safety/storage/rendering and placement events. */
public final class RiftHoleAdapter implements LocationSpellAdapter {
    private static final String EXPIRY = "irons_nouveau_rift_expiry";
    public boolean applyAt(Resolution ctx, HitResult hit) {
        if (!(ctx.caster() instanceof ServerPlayer player) || !(hit instanceof BlockHitResult block)
                || hit.getType() != HitResult.Type.BLOCK
                || !ApprenticeCodexServerConfig.isRiftHoleDimensionAllowed(ctx.world().dimension().location())) return false;
        var origin = block.getBlockPos();
        double range = ((RiftHole)ctx.spell()).getClientBlockTargetingRange(ctx.level(), ctx.caster());
        if (!ctx.world().hasChunkAt(origin) || player.getEyePosition().distanceToSqr(hit.getLocation()) > range * range
                || !RiftHoleBlockSafety.isTargetBlock(ctx.world(), origin) || !RiftHoleBlockSafety.canReplace(ctx.world(), origin)) return false;
        var normal = block.getDirection(); var tunnel = UUID.randomUUID();
        long expiry = ctx.world().getGameTime() + EffectResources.ticks(200 * ctx.duration());
        int placed = 0;
        // Same 3x3 plane/depth as the native plan; no block entities, fluids, circuitry or denylisted blocks.
        int depth = Math.max(1, (int)Math.floor(range));
        for (int layer = 0; layer < depth; layer++) {
            var center = origin.relative(normal.getOpposite(), layer);
            if (!ctx.world().hasChunkAt(center) || !ctx.world().getWorldBorder().isWithinBounds(center)) break;
            for (int a=-1; a<=1; a++) for (int b=-1; b<=1; b++) {
                var pos = switch(normal.getAxis()) { case X -> center.offset(0,a,b); case Y -> center.offset(a,0,b); case Z -> center.offset(a,b,0); };
                if (!ctx.world().hasChunkAt(pos) || ctx.world().isOutsideBuildHeight(pos)
                        || !ctx.world().getWorldBorder().isWithinBounds(pos) || !RiftHoleBlockSafety.canReplace(ctx.world(),pos)) continue;
                var original = ctx.world().getBlockState(pos);
                if (!BlockTools.tryPlaceBlockByEntity(ctx.world(), player, pos, BlockRegistry.RIFT_HOLE.get().defaultBlockState(), normal)) continue;
                if (!(ctx.world().getBlockEntity(pos) instanceof RiftHoleBlockEntity hole)) {
                    ctx.world().setBlockAndUpdate(pos, original); continue;
                }
                hole.initialize(original, player.getUUID(), tunnel, expiry);
                hole.getPersistentData().putLong(EXPIRY, expiry); hole.setChanged();
                placed++;
                var p=pos.getCenter(); ctx.world().sendParticles(ParticleTypes.REVERSE_PORTAL,p.x,p.y,p.z,3,.15,.15,.15,0);
            }
        }
        return placed > 0;
    }
    /** Opt-in ticker; persisted timestamp restores the native original state after chunk/server reload. */
    public static void tick(BlockEntity entity) {
        var level=entity.getLevel();
        if (level==null || level.isClientSide || !entity.getPersistentData().contains(EXPIRY)
                || level.getGameTime()<entity.getPersistentData().getLong(EXPIRY)) return;
        if (entity instanceof RiftHoleBlockEntity hole) level.setBlockAndUpdate(entity.getBlockPos(),hole.getOriginalState());
    }
}
