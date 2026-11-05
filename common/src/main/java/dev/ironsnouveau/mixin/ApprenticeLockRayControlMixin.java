package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.ApprenticeChannelScope;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.lockonray.LockOnRay",remap=false)
public abstract class ApprenticeLockRayControlMixin {
 @WrapMethod(method="cancel",remap=false)
 private static void ironsNouveau$cancel(LivingEntity actor,MagicData data,Operation<Void> original){var f=ApprenticeChannelScope.current();if(f!=null&&f.ray()&&f.data()==data){f.cancel();return;}original.call(actor,data);}
}
