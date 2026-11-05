package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import jp.aquafactory.apprenticecodex.registry.BlockRegistry;
import jp.aquafactory.apprenticecodex.spell.personalshelf.PersonalShelfChestBlockEntity;
import jp.aquafactory.apprenticecodex.utility.BlockTools;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;

/** Uses the native personal inventory block, permissions and owner-distance expiry. */
public final class PersonalShelfAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        if (!(ctx.caster() instanceof ServerPlayer owner)) return false;
        BlockPos pos;
        Direction face;
        if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
            face = block.getDirection();
            if (!ctx.world().hasChunkAt(block.getBlockPos())) return false;
            pos = ctx.world().getBlockState(block.getBlockPos()).canBeReplaced()
                    ? block.getBlockPos() : block.getBlockPos().relative(face);
        } else if (hit instanceof EntityHitResult selected) {
            pos = selected.getEntity().blockPosition();
            face = Direction.UP;
        } else return false;
        // Match the native block's per-axis owner lifetime range, including remote Ars hits.
        if (Math.abs(pos.getX() - owner.getX()) > 8 || Math.abs(pos.getY() - owner.getY()) > 8
                || Math.abs(pos.getZ() - owner.getZ()) > 8 || !ctx.world().hasChunkAt(pos)
                || !ctx.world().getWorldBorder().isWithinBounds(pos) || ctx.world().isOutsideBuildHeight(pos)
                || !ctx.world().getBlockState(pos).canBeReplaced()) return false;
        var state = BlockRegistry.PERSONAL_SHELF_CHEST.get().defaultBlockState();
        if (!BlockTools.tryPlaceBlockByEntity(ctx.world(), owner, pos, state, face)) return false;
        if (!(ctx.world().getBlockEntity(pos) instanceof PersonalShelfChestBlockEntity shelf)) return false;
        // The export port faces back into the clicked neighbour, like BlockTools.PlaceData.
        shelf.setShelfData(owner, owner.isShiftKeyDown(), face.getOpposite());
        shelf.setLifeRange(8);
        var center = pos.getCenter();
        ctx.world().sendParticles(ParticleTypes.REVERSE_PORTAL, center.x, center.y, center.z, 32, .5, .5, .5, .05);
        return true;
    }
}
