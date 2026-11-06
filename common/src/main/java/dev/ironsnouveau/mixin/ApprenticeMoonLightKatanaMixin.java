package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.moonlight.MoonLightKatanaEntity", remap = false)
public abstract class ApprenticeMoonLightKatanaMixin implements MoonLightState {
    @Unique private MoonLightScope ironsNouveau$scope;
    public MoonLightScope ironsNouveau$moon() { return ironsNouveau$scope; }
    public void ironsNouveau$moon(MoonLightScope scope) { ironsNouveau$scope = scope; }
    @WrapMethod(method = "getStandbyPosition", remap = false)
    private Vec3 ironsNouveau$position(Operation<Vec3> original) { return ironsNouveau$scope == null ? original.call() : ironsNouveau$scope.standby(); }
    @WrapMethod(method = "tickOnServer", remap = false)
    private void ironsNouveau$tick(ServerLevel world, Operation<Void> original) {
        var scope = ironsNouveau$scope;
        if (scope == null) { original.call(world); return; }
        if (!scope.anchor.valid(world, scope.ctx.context())) { ((Entity) (Object) this).discard(); return; }
        scope.run(() -> { original.call(world); return null; });
    }
    @WrapOperation(method = "tickOnServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F", remap = true), remap = false)
    private float ironsNouveau$yaw(LivingEntity owner, Operation<Float> original) { return ironsNouveau$scope == null ? original.call(owner) : ironsNouveau$scope.yaw(); }
    @WrapOperation(method = "tickOnServer", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getXRot()F", remap = true), remap = false)
    private float ironsNouveau$pitch(LivingEntity owner, Operation<Float> original) { return ironsNouveau$scope == null ? original.call(owner) : ironsNouveau$scope.pitch(); }
}
