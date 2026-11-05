package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.MistActors;
import jp.aquafactory.apprenticecodex.registry.TagRegistry;
import jp.aquafactory.apprenticecodex.config.ApprenticeCodexServerConfig;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.mistform.MistFormCollisionHelper",remap=false)
public abstract class ApprenticeMistCollisionMixin {
    @Inject(method="canPassThrough",at=@At("HEAD"),cancellable=true)
    private static void ironsNouveau$actor(BlockState state,CollisionContext context,CallbackInfoReturnable<Boolean> cir) {
        if(context instanceof EntityCollisionContext entity && MistActors.active(entity.getEntity()))
            cir.setReturnValue(state.is(TagRegistry.Blocks.MIST_FORM_PASSABLE)
                    && !ApprenticeCodexServerConfig.isMistFormPassableBlockDenied(state));
    }
}
