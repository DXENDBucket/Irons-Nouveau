package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.MoonLightScope;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.moonlight.MoonLight", remap = false)
public abstract class ApprenticeMoonLightSpawnMixin {
    @WrapOperation(method = "spawnChargeCut", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getLookAngle()Lnet/minecraft/world/phys/Vec3;", remap = true), remap = false)
    private Vec3 ironsNouveau$direction(LivingEntity owner, Operation<Vec3> original) { var s = MoonLightScope.current(); return s == null ? original.call(owner) : s.direction(); }
    @WrapOperation(method = "spawnChargeCut", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;position()Lnet/minecraft/world/phys/Vec3;", remap = true), remap = false)
    private Vec3 ironsNouveau$origin(LivingEntity owner, Operation<Vec3> original) { var s = MoonLightScope.current(); return s == null ? original.call(owner) : s.cutBase(); }
    @WrapOperation(method = "spawnChargeCut", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getYRot()F", remap = true), remap = false)
    private float ironsNouveau$yaw(LivingEntity owner, Operation<Float> original) { var s = MoonLightScope.current(); return s == null ? original.call(owner) : s.yaw(); }
    @WrapOperation(method = "spawnChargeCut", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getXRot()F", remap = true), remap = false)
    private float ironsNouveau$pitch(LivingEntity owner, Operation<Float> original) { var s = MoonLightScope.current(); return s == null ? original.call(owner) : s.pitch(); }
    @WrapOperation(method = "spawnChargeCut", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z", remap = true), remap = false)
    private boolean ironsNouveau$payload(Level world, Entity cut, Operation<Boolean> original) {
        var s = MoonLightScope.current(); if (s != null) s.bind(cut, true);
        return original.call(world, cut);
    }
}
