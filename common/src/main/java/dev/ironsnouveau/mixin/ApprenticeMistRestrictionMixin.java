package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.MistActors;
import jp.aquafactory.apprenticecodex.registry.TagRegistry;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.mistform.MistFormMovementRestrictionHelper",remap=false)
public abstract class ApprenticeMistRestrictionMixin {
    @Inject(method="ignoresMovementRestriction",at=@At("HEAD"),cancellable=true)
    private static void ironsNouveau$actor(Entity entity,BlockState state,CallbackInfoReturnable<Boolean> cir) {
        if(MistActors.active(entity))cir.setReturnValue(state.is(TagRegistry.Blocks.MIST_FORM_IGNORES_MOVEMENT_RESTRICTION));
    }
}
