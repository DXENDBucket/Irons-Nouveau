package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.ApprenticeChannelScope;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets={"jp.aquafactory.apprenticecodex.spell.manamending.ManaMending","jp.aquafactory.apprenticecodex.spell.manacharge.ManaCharge","jp.aquafactory.apprenticecodex.spell.lockonray.LockOnRay","jp.aquafactory.apprenticecodex.spell.phalanxcharge.PhalanxCharge","jp.aquafactory.apprenticecodex.spell.mysticshield.MysticShield"},remap=false)
public abstract class ApprenticeChannelPowerMixin {
 @WrapMethod(method={"getMendingAmountPerProcess","getManaRechargePerSecond","getDamage","getBaseBeamLength","getReflectDamageMultiplier"},remap=false)
 private float ironsNouveau$power(int rank,LivingEntity actor,Operation<Float> original){var f=ApprenticeChannelScope.current();return original.call(rank,f!=null&&f.resolution().spell()==(Object)this?f.resolution().caster():actor);}
}
