package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.CelestialOrigin;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.utility.CombatTools",remap=false)
public abstract class ApprenticeCelestialTargetsMixin {
    @WrapMethod(method="isValidCombatTarget(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;)Z",remap=false)
    private static boolean ironsNouveau$target(Entity target,Entity owner,Operation<Boolean> original){return dev.ironsnouveau.compat.apprentice.TiroScope.allowed(target)&&dev.ironsnouveau.compat.apprentice.GunBinding.allowed(target)&&CelestialOrigin.allowed(target)&&original.call(target,owner);}
}
