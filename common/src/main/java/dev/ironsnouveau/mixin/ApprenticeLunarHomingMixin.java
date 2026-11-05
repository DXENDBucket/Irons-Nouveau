package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.Entity;
import dev.ironsnouveau.compat.apprentice.IceProjectileState;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.lunaraim.LunarAimArrowEntity",remap=false)
public abstract class ApprenticeLunarHomingMixin {
    @Inject(method="updateHoming",at=@At("RETURN"))
    private void ironsNouveau$speed(Entity target,CallbackInfo ci){
        var state=(IceProjectileState)this;var session=state.ironsNouveau$session();
        if(session!=null){var self=(Entity)(Object)this;self.setDeltaMovement(self.getDeltaMovement().scale(session.plan().modifiers().speedMultiplier()));}
    }
}
