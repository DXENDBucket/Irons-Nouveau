package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeShockAccess;
import dev.arsconflux.api.execution.ExecutionAnchor;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.shock.ShockBoltEntity;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import net.minecraft.world.phys.*;

/** Ars supplies the selected endpoint; native damage and the complete native bolt renderer remain in use. */
public final class ShockAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        if (hit == null || !ctx.world().hasChunkAt(net.minecraft.core.BlockPos.containing(hit.getLocation()))) return false;
        var raw = hit instanceof EntityHitResult e ? e.getEntity() : null;
        var target = raw == null ? null : CombatTools.resolutePartEntity(raw);
        if (target != null && (!CombatTools.isValidCombatTarget(target, ctx.damageOwner())
                || dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(), target))) return false;
        var actor = ctx.executor();
        var forward = ExecutionAnchor.viewDirection(actor);
        var start = actor.getEyePosition().add(0, -.22, 0).add(forward.scale(.55));
        var end = hit.getLocation();
        var bolt = new ShockBoltEntity(EntityRegistry.SHOCK_BOLT.get(), ctx.world());
        ApprenticeAnchors.place(bolt, start, end.subtract(start));
        bolt.setup(end, 5 + ctx.world().random.nextInt(4), ctx.world().random.nextInt(), target != null);
        if (!EffectResources.spawnOnce(ctx, bolt, 12)) return false;
        if (target != null) CombatTools.applyDamage(target, ((ApprenticeShockAccess)ctx.spell()).ironsNouveau$damage(ctx.level(), ctx.caster()),
                CombatTools.getDamageSource(ctx.world(), bolt, ctx.damageOwner(), jp.aquafactory.apprenticecodex.damage.DamageTypes.SHOCK),
                ctx.spell().getSchoolType(), CombatTools.KnockbackTypes.DEFAULT);
        return true;
    }
}
