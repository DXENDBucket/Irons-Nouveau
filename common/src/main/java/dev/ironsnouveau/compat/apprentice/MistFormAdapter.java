package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeMistAccess;
import jp.aquafactory.apprenticecodex.utility.SummonedFirearmTools;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;

public final class MistFormAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        if (!(hit instanceof EntityHitResult selected) || !(selected.getEntity() instanceof LivingEntity host)
                || !host.isAlive() || host.isSpectator() || !Targeting.alliedExecutor(ctx.caster(), host)) return false;
        int duration = EffectResources.ticks(((ApprenticeMistAccess)ctx.spell()).ironsNouveau$duration(ctx.level(),ctx.caster())*ctx.duration());
        boolean applied = false;
        for (var actor : Targeting.select(ctx.world(),ctx.caster(),hit,AugmentScaling.radius(ctx.stats().getAoeMultiplier()),false)) {
            if (!Targeting.alliedExecutor(ctx.caster(),actor)) continue;
            if (MistPlatform.apply(actor,ctx.caster(),duration)) {
                SummonedFirearmTools.suppressNearbyAwareness(ctx.world(),actor,actor,32);
                applied = true;
            }
        }
        return applied;
    }
}
