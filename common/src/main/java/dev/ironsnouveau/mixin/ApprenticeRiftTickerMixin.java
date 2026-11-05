package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.RiftHoleAdapter;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Vanilla ticker installation is mapped on Forge; optional types never enter this signature. */
@Mixin(LevelChunk.class)
public abstract class ApprenticeRiftTickerMixin {
    @WrapOperation(method="updateBlockEntityTicker",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/block/EntityBlock;getTicker(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/world/level/block/entity/BlockEntityType;)Lnet/minecraft/world/level/block/entity/BlockEntityTicker;"))
    private <T extends BlockEntity> BlockEntityTicker<T> ironsNouveau$restore(EntityBlock block,Level world,BlockState state,
            BlockEntityType<T> type,Operation<BlockEntityTicker<T>> original) {
        var nativeTicker=original.call(block,world,state,type);
        if(world.isClientSide || !BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().equals("apprenticecodex:rift_hole"))return nativeTicker;
        return (level,pos,blockState,entity)-> {
            if(nativeTicker!=null)nativeTicker.tick(level,pos,blockState,entity);
            RiftHoleAdapter.tick(entity);
        };
    }
}
