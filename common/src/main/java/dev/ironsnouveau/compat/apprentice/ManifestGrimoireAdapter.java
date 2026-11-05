package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import jp.aquafactory.apprenticecodex.registry.ItemRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;

/** Creates the original personal Ender Grimoire item, not a copied spell inventory. */
public final class ManifestGrimoireAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null) return false;
        var sample = anchor.sample();
        Vec3 pos = sample.origin();
        if (anchor.entity() != null) {
            var direction = sample.direction();
            pos = pos.add(new Vec3(direction.x, 0, direction.z).normalize().scale(1.5));
        } else if (hit instanceof BlockHitResult block && hit.getType() == HitResult.Type.BLOCK) {
            var face = block.getDirection();
            pos = hit.getLocation().add(face.getStepX() * .2, face.getStepY() * .2, face.getStepZ() * .2);
        }
        var blockPos = BlockPos.containing(pos);
        if (!ctx.world().hasChunkAt(blockPos) || ctx.world().isOutsideBuildHeight(blockPos)
                || !ctx.world().getWorldBorder().isWithinBounds(blockPos)) return false;
        var item = new ItemEntity(ctx.world(), pos.x, pos.y, pos.z, new ItemStack(ItemRegistry.ENDER_GRIMOIRE.get()));
        item.setNoGravity(true);
        item.setDeltaMovement(Vec3.ZERO);
        item.setPickUpDelay(20);
        if (!ctx.world().noCollision(item) || !ctx.world().addFreshEntity(item)) return false;
        ctx.world().sendParticles(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 4, .2, .2, .2, .01);
        ctx.world().sendParticles(ParticleTypes.FIREWORK, pos.x, pos.y, pos.z, 6, .2, .2, .2, .01);
        ctx.world().sendParticles(ParticleTypes.PORTAL, pos.x, pos.y, pos.z, 32, .2, .2, .2, .01);
        return true;
    }
}
