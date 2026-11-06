package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import dev.ironsnouveau.compat.apprentice.NaturePayload;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.utility.CombatTools",remap=false)
public abstract class ApprenticeNatureCombatMixin {
 @WrapMethod(method="isProtectedCombatTarget",remap=false)
 private static boolean ironsNouveau$allies(Entity target,Entity owner,CombatTools.CombatTargetPolicy policy,Operation<Boolean> original){return NaturePayload.protects(target)||dev.ironsnouveau.compat.apprentice.MachineBinding.protects(target)||dev.ironsnouveau.compat.apprentice.AlchemyBinding.protects(target)||original.call(target,owner,policy);}
}
