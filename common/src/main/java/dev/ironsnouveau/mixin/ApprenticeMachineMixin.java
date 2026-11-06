package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Pseudo @Mixin(targets={
    "jp.aquafactory.apprenticecodex.spell.tinylumberjack.TinyLumberjackSawEntity",
    "jp.aquafactory.apprenticecodex.spell.worldflatter.WorldFlatterDrillEntity",
    "jp.aquafactory.apprenticecodex.spell.grindrunner.GrindRunnerWheelEntity"},remap=false)
public abstract class ApprenticeMachineMixin implements NativeMachineState {
    @Unique private MachineBinding ironsNouveau$binding;
    public MachineBinding ironsNouveau$machine() { return ironsNouveau$binding; }
    public void ironsNouveau$machine(MachineBinding binding) { ironsNouveau$binding=binding; }
    @Inject(method="getStandbyPosition",at=@At("HEAD"),cancellable=true)
    private void ironsNouveau$standby(CallbackInfoReturnable<Vec3> cir) {
        var b=ironsNouveau$binding;if(b!=null&&b.kind!=MachineKind.WHEEL)cir.setReturnValue(b.standby());
    }
    @WrapMethod(method="tickOnServer")
    private void ironsNouveau$tick(ServerLevel world,Operation<Void> original) {
        var b=ironsNouveau$binding;
        if(b==null){original.call(world);return;}
        if(b.beforeTick())b.run(()->{b.updateTarget();original.call(world);});
    }
}
