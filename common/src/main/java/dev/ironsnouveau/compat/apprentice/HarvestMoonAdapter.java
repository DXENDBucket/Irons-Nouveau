package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.mixin.ApprenticeHarvestAccess;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;

/** Native player harvesting handles mature plants, regrowth, drops and optional shearing. */
public final class HarvestMoonAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        if (!(ctx.caster() instanceof ServerPlayer player) || !(hit instanceof EntityHitResult selected) || selected.getEntity() != player) return false;
        try (var scope = new HarvestMoonScope(AugmentScaling.radius(ctx.stats().getAoeMultiplier()))) {
            int range = Math.max(1, (int) Math.floor(((ApprenticeHarvestAccess)ctx.spell()).ironsNouveau$range(ctx.level(), player)));
            var center = player.blockPosition();
            if (!ctx.world().hasChunksAt(center.offset(-range, 0, -range), center.offset(range, 0, range))) return false;
            ctx.spell().onCast(ctx.world(), ctx.level(), player, CastSource.NONE, new MagicData());
            return scope.submitted;
        }
    }
}
