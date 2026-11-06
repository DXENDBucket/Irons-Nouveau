package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.TreasureScanScope;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.treasuredivination.TreasureDivination", remap=false)
public abstract class ApprenticeTreasureMixin {
    @Inject(method="shouldScanThisTick", at=@At("HEAD"), cancellable=true)
    private void ironsNouveau$scanClock(int level, LivingEntity caster, MagicData data, CallbackInfoReturnable<Boolean> cir) {
        if (TreasureScanScope.current() != null) cir.setReturnValue(true);
    }

    @WrapOperation(method="onServerCastTick", at=@At(value="INVOKE", target="Ljp/aquafactory/apprenticecodex/utility/MagicTools;cancelCasting(Lnet/minecraft/world/entity/LivingEntity;Z)V"))
    private void ironsNouveau$cancel(LivingEntity caster, boolean finish, Operation<Void> original) {
        var scope = TreasureScanScope.current();
        if (scope == null) original.call(caster, finish);
        else scope.cancelled = true;
    }
}
