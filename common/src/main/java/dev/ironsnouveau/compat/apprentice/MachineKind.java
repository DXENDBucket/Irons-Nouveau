package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.*;
import jp.aquafactory.apprenticecodex.entity.SummonWeaponEntity;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.tinylumberjack.*;
import jp.aquafactory.apprenticecodex.spell.worldflatter.*;
import jp.aquafactory.apprenticecodex.spell.grindrunner.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** Only construction parameters differ; movement, attacks and processing remain native. */
public enum MachineKind {
    SAW, DRILL, WHEEL;

    public SummonWeaponEntity create(Resolution ctx, LivingEntity actor, Vec3 ground) {
        int rank = ctx.level();
        if (this == SAW) {
            var values = (ApprenticeSawAccess) ctx.spell();
            var saw = new TinyLumberjackSawEntity(EntityRegistry.TINY_LUMBERJACK_SAW.get(), ctx.world(), actor);
            saw.setDamage(values.ironsNouveau$damage(rank, ctx.caster()));
            saw.setReachSpeed(values.ironsNouveau$reach());
            saw.setToolSpeed(values.ironsNouveau$speed(rank, ctx.caster()));
            return saw;
        }
        if (this == DRILL) {
            var values = (ApprenticeDrillAccess) ctx.spell();
            var drill = new WorldFlatterDrillEntity(EntityRegistry.WORLD_FLATTER_DRILL.get(), ctx.world(), actor);
            drill.setDamage(values.ironsNouveau$damage(rank, ctx.caster()));
            drill.setToolSpeed(values.ironsNouveau$speed(rank, ctx.caster()));
            drill.setPenetratedArmorAmplifier(values.ironsNouveau$armor(rank, ctx.caster()));
            return drill;
        }
        var values = (ApprenticeWheelAccess) ctx.spell();
        var wheel = new GrindRunnerWheelEntity(EntityRegistry.GRIND_RUNNER_WHEEL.get(), ctx.world(), actor);
        wheel.setSummonSettings(ground, 4, 5);
        wheel.setLaunchSettings(values.ironsNouveau$launch(rank, ctx.caster()));
        wheel.setDamage(values.ironsNouveau$damage(rank, ctx.caster()));
        wheel.setGrindItemPerSecond(values.ironsNouveau$processing(rank, ctx.caster()));
        return wheel;
    }

    public void complete(Resolution ctx, LivingEntity actor, MagicData data, SummonWeaponEntity weapon) {
        if (this == WHEEL) ((GrindRunner)ctx.spell()).onCastCompleteWithWeapon(ctx.world(),ctx.level(),actor,data,false,(GrindRunnerWheelEntity)weapon);
        // All three native completion callbacks return RELEASE_WEAPON.
        weapon.releaseWeapon();
    }
}
