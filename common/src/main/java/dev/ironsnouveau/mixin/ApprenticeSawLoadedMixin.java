package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.MachineBinding;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tinylumberjack.TinyLumberjackSawEntity",remap=false)
public abstract class ApprenticeSawLoadedMixin {
    @WrapOperation(method="countConnectedLogs",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",remap=true),remap=false)
    private static BlockState ironsNouveau$loaded(Level world,BlockPos pos,Operation<BlockState> original) {
        return MachineBinding.current()!=null&&(!world.hasChunkAt(pos)||world.isOutsideBuildHeight(pos)||!world.getWorldBorder().isWithinBounds(pos))?Blocks.AIR.defaultBlockState():original.call(world,pos);
    }
}
