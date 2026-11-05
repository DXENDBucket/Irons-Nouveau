package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.GunBinding;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
@Pseudo @Mixin(targets={"jp.aquafactory.apprenticecodex.spell.commencefire.CommenceFireRifleEntity","jp.aquafactory.apprenticecodex.spell.flyswatter.FlySwatterLauncherEntity","jp.aquafactory.apprenticecodex.spell.dualacrobat.DualAcrobatSmgEntity"},remap=false)
public abstract class ApprenticeGunYawMixin {
 @ModifyExpressionValue(method={"tickOnServer","updateFormation"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;m_146908_()F"),remap=false)
 private float ironsNouveau$yaw(float nativeYaw){var b=GunBinding.current();return b==null?nativeYaw:b.yaw();}
}
