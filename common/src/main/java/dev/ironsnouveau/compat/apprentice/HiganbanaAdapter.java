package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.arsconflux.api.damage.NativeSpellDamage;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeHiganbanaAccess;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.AbstractSummonWeaponSpell;
import jp.aquafactory.apprenticecodex.spell.higanbana.*;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.*;

/** Native Higanbana stays at its initial position; the owner is not the spatial anchor. */
public final class HiganbanaAdapter implements LocationSpellAdapter {
    @Override public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ExecutionAnchor.beneficial(ctx.withTarget(hit).context(), ExecutionAnchor.Basis.EYES, Vec3.ZERO);
        if (anchor == null || !anchor.valid(ctx.world(), ctx.context())) return false;
        if (anchor.entity() == null) return summon(ctx.withTarget(hit), anchor);
        boolean applied = false;
        for (var actor : Targeting.select(ctx.world(), ctx.caster(), hit,
                AugmentScaling.radius(ctx.stats().getAoeMultiplier()), false)) {
            if (!Targeting.alliedExecutor(ctx.caster(), actor)) continue;
            applied |= summon(ctx.withTarget(new EntityHitResult(actor)).withExecutor(actor),
                    ExecutionAnchor.entity(actor, ExecutionAnchor.Basis.EYES, Vec3.ZERO));
        }
        return applied;
    }
    private boolean summon(Resolution ctx, ExecutionAnchor anchor) {
        var spell = (Higanbana)ctx.spell();
        var pose = anchor.sample();
        var horizontal = new Vec3(pose.direction().x, 0, pose.direction().z);
        if (horizontal.lengthSqr() < 1e-10) {
            var actor = anchor.entity() == null ? ctx.caster() : anchor.entity();
            horizontal = Vec3.directionFromRotation(0, actor.getYHeadRot());
        }
        horizontal = horizontal.normalize();
        var weapon = new HiganbanaKatanaEntity(EntityRegistry.HIGANBANA_KATANA.get(), ctx.world(), ctx.damageOwner());
        // Match the native eye-height and forward offset for entity execution. Block execution uses its selected point.
        weapon.setPos(anchor.entity() == null ? pose.origin() : pose.origin().add(0, -.75, 0));
        if (anchor.entity() != null) weapon.move(MoverType.SELF, horizontal.scale(.9));
        weapon.setYRot((float)Math.toDegrees(Math.atan2(-horizontal.x, horizontal.z)));
        weapon.setXRot(0);
        weapon.yRotO = weapon.getYRot(); weapon.xRotO = 0;
        var data = new MagicData();
        try {
            ((ApprenticeHiganbanaAccess)spell).ironsNouveau$initialize(ctx.world(), ctx.level(), ctx.caster(), data, weapon);
            NativeSpellDamage.bind(weapon, ctx.context());
            if (!EffectResources.spawnOnce(ctx, weapon, 100)) { weapon.discard(); return false; }
            if (spell.onCastCompleteWithWeapon(ctx.world(), ctx.level(), ctx.caster(), data, false, weapon)
                    == AbstractSummonWeaponSpell.CompleteCastTypes.RELEASE_WEAPON) weapon.releaseWeapon();
            return true;
        } catch (RuntimeException | Error failure) {
            weapon.releaseWeapon();
            throw failure;
        }
    }
}
