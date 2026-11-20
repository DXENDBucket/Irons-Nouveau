package dev.ironsnouveau.mixin;

import com.hollingsworth.arsnouveau.common.block.tile.ScribesTile;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ScribesTile.class, remap = false)
public abstract class ScribeScrollPreviewMixin {
    @WrapOperation(method = "takeNearby", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraft/world/level/Level;getCapability(Lnet/neoforged/neoforge/capabilities/BlockCapability;Lnet/minecraft/core/BlockPos;Ljava/lang/Object;)Ljava/lang/Object;"))
    private Object ironsNouveau$skipScrollForge(Level level, BlockCapability<?, ?> capability,
                                               BlockPos pos, Object context, Operation<Object> original) {
        Object inventory = original.call(level, capability, pos, context);
        // Some setups expose an inventory capability for this block. Its menu preview cannot pay for a scroll.
        return inventory != null && level.getBlockEntity(pos) instanceof ScrollForgeTile ? null : inventory;
    }
}
