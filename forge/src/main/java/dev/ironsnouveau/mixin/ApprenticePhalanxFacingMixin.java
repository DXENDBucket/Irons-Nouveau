package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ironsnouveau.compat.apprentice.HolyDefenses;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.phalanxcharge.PhalanxWeaponryEntity",remap=false)
public abstract class ApprenticePhalanxFacingMixin {
    @ModifyExpressionValue(method={"tickThrust","applyGuardRotation","applyAttackStandbyRotation"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;m_146908_()F"),remap=false)
    private float ironsNouveau$yaw(float original,@Local(argsOnly=true) LivingEntity actor) {
        return HolyDefenses.current()==null?original:actor.getYHeadRot();
    }
}
