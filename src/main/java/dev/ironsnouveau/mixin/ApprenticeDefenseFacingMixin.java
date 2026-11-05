package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.ironsnouveau.compat.apprentice.HolyDefenses;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets={"jp.aquafactory.apprenticecodex.spell.forcefield.ForceFieldDefenseEvent","jp.aquafactory.apprenticecodex.spell.mysticshield.MysticShieldDefenseEvent"},remap=false)
public abstract class ApprenticeDefenseFacingMixin {
    @ModifyExpressionValue(method={"resolveShieldCenter","resolveHorizontalFacing","releaseStoredDamage","getMeleeInterceptPosition","getMeleeInterceptNormal","getRangedInterceptPosition"},at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;"),remap=false)
    private static Vec3 ironsNouveau$look(Vec3 original,@Local(argsOnly=true) LivingEntity actor) {
        var defense=HolyDefenses.facing(actor); return defense==null?original:defense.direction();
    }
}
