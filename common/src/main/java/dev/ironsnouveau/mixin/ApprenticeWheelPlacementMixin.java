package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.MachinePlacement;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.grindrunner.GrindRunner",remap=false)
public abstract class ApprenticeWheelPlacementMixin {
    @Inject(method="resolveSummonBasePosition",at=@At("HEAD"),cancellable=true)
    private void ironsNouveau$point(Level world,LivingEntity caster,CallbackInfoReturnable<Vec3> cir) {
        var point=MachinePlacement.current();if(point!=null)cir.setReturnValue(point);
    }
}
