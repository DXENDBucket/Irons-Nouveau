package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.LensScope;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.otherworldlens.OtherworldLensSessionManager",remap=false)
public abstract class ApprenticeLensCleanupMixin {
    @WrapOperation(method="finish(Ljava/util/UUID;Lnet/minecraft/server/MinecraftServer;Ljp/aquafactory/apprenticecodex/spell/otherworldlens/OtherworldLensSessionManager$EndReason;)V",
            at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",remap=true),remap=false)
    private static BlockState ironsNouveau$loaded(ServerLevel world,BlockPos pos,Operation<BlockState> original) {
        // Remove the native session without reloading an unloaded chunk. Its native orphan check clears the block on return.
        return LensScope.current()!=null&&!world.hasChunkAt(pos)?Blocks.AIR.defaultBlockState():original.call(world,pos);
    }
}
