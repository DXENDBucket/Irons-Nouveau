package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import jp.aquafactory.apprenticecodex.utility.BlockTargetData;
import net.minecraft.core.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
/** The Ars hit supplies placement, without performing a second caster-eye raycast. */
public final class IcePlacement {
    public static BlockTargetData target(Resolution ctx,HitResult hit) {
        BlockPos pos;Direction face;BlockPos support;
        if(hit instanceof BlockHitResult block && hit.getType()==HitResult.Type.BLOCK) {
            face=block.getDirection();support=block.getBlockPos();pos=support.relative(face);
        } else if(hit instanceof EntityHitResult selected) {
            pos=selected.getEntity().blockPosition();face=Direction.UP;support=pos.below();
        } else return null;
        if(!ctx.world().hasChunkAt(pos)||!ctx.world().getWorldBorder().isWithinBounds(pos)||ctx.world().isOutsideBuildHeight(pos))return null;
        if(ctx.caster() instanceof Player player && (!ctx.world().mayInteract(player,pos)||!player.mayUseItemAt(pos,face,ItemStack.EMPTY)))return null;
        var data=new BlockTargetData();data.setTarget(support,face,hit.getLocation(),pos,face.getOpposite());return data;
    }
    private IcePlacement(){}
}
