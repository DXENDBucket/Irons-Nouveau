package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.redspace.ironsspellbooks.block.scroll_forge.ScrollForgeTile;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.common.util.NonNullSupplier;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = ScrollForgeTile.class, remap = false)
public abstract class ScrollForgeCapabilityMixin {
    @WrapOperation(method = "<init>", at = @At(value = "INVOKE", remap = false,
            target = "Lnet/minecraftforge/common/util/LazyOptional;of(Lnet/minecraftforge/common/util/NonNullSupplier;)Lnet/minecraftforge/common/util/LazyOptional;"))
    private LazyOptional<IItemHandler> ironsNouveau$exposeInputsOnly(
            NonNullSupplier<IItemHandlerModifiable> inventory, Operation<LazyOptional<IItemHandler>> original) {
        return original.call((NonNullSupplier<IItemHandler>) () -> {
            IItemHandlerModifiable handler = inventory.get();
            // The final slot is a preview. Iron charges for it in the menu's onTake callback.
            return new RangedWrapper(handler, 0, handler.getSlots() - 1);
        });
    }
}
