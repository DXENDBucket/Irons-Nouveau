package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeFrostRuneAccess;
import jp.aquafactory.apprenticecodex.registry.BlockRegistry;
import jp.aquafactory.apprenticecodex.spell.frostrune.*;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.HitResult;
public final class FrostRuneAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx,HitResult hit) {
        var target=IcePlacement.target(ctx,hit);if(target==null)return false;
        var pos=target.getPlacePos();var face=target.getPlaceFacing();
        var state=BlockRegistry.FROST_RUNE_TRAP.get().defaultBlockState().setValue(FrostRuneTrapBlock.FACING,face);
        if(!ctx.world().getBlockState(pos).canBeReplaced()||!state.canSurvive(ctx.world(),pos))return false;
        if(!ctx.world().setBlock(pos,state,3))return false;
        if(!(ctx.world().getBlockEntity(pos) instanceof FrostRuneTrapBlockEntity trap))return false;
        var spell=(ApprenticeFrostRuneAccess)ctx.spell();
        var visual=face.getAxis().isVertical()?ctx.caster().getDirection().getOpposite():Direction.DOWN;
        trap.initialize(ctx.damageOwner(),visual,spell.ironsNouveau$damage(ctx.level(),ctx.caster()),EffectResources.ticks(spell.ironsNouveau$duration(ctx.level(),ctx.caster())*ctx.duration()));
        FrostRunePower.bind(trap,ctx);return true;
    }
}
