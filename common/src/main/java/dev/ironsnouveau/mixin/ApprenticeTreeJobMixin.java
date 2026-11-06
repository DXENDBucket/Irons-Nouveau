package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.MachineBinding;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tinylumberjack.TinyLumberjackJob",remap=false)
public abstract class ApprenticeTreeJobMixin {
    @Shadow @Final private ServerPlayer starter;
    @Shadow private boolean complete;
    @Unique private boolean ironsNouveau$managed;
    @Inject(method="<init>",at=@At("TAIL"))
    private void ironsNouveau$mark(BlockPos origin,int budget,ServerPlayer starter,CallbackInfo ci) {
        ironsNouveau$managed=MachineBinding.current()!=null;
    }
    @Inject(method="tick",at=@At("HEAD"),cancellable=true)
    private void ironsNouveau$owner(ServerLevel world,CallbackInfo ci) {
        if(ironsNouveau$managed&&(!starter.isAlive()||starter.isRemoved()||starter.level()!=world)) { complete=true;ci.cancel(); }
    }
    @WrapOperation(method={"tick","enqueueLogNeighbors","processLeaves","enqueueLeaf"},at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerLevel;getBlockState(Lnet/minecraft/core/BlockPos;)Lnet/minecraft/world/level/block/state/BlockState;",remap=true),remap=false)
    private BlockState ironsNouveau$loaded(ServerLevel world,BlockPos pos,Operation<BlockState> original) {
        return ironsNouveau$managed&&(!world.hasChunkAt(pos)||world.isOutsideBuildHeight(pos)||!world.getWorldBorder().isWithinBounds(pos))?Blocks.AIR.defaultBlockState():original.call(world,pos);
    }
}
