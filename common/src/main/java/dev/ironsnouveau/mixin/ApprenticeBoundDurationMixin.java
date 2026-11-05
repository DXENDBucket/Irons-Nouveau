package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.BoundWeaponScope;
import org.spongepowered.asm.mixin.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Pseudo @Mixin(targets={"jp.aquafactory.apprenticecodex.spell.boundsword.BoundSword","jp.aquafactory.apprenticecodex.spell.boundbow.BoundBow"},remap=false)
public abstract class ApprenticeBoundDurationMixin {
 @WrapMethod(method="getDuration",remap=false) private int ironsNouveau$duration(Operation<Integer> original){return BoundWeaponScope.duration(original.call());}
}
