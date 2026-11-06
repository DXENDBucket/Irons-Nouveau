package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

/** Resolve native hand/XP rules atomically at the Ars effect's actual activation. */
public final class ManaTranscriptionAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer player)) return false;
        var data = new MagicData();
        try {
            if (!ctx.spell().checkPreCastConditions(ctx.world(), ctx.level(), player, data)) return false;
            var main = player.getMainHandItem().copy();
            var off = player.getInventory().offhand.get(0).copy();
            ctx.spell().onServerPreCast(ctx.world(), ctx.level(), player, data);
            ctx.spell().onCast(ctx.world(), ctx.level(), player, CastSource.NONE, data);
            // The native callback can still reject the locked operation. A failure must not spend Mana.
            return !ItemStack.matches(main, player.getMainHandItem()) || !ItemStack.matches(off, player.getInventory().offhand.get(0));
        } finally {
            data.resetAdditionalCastData();
            data.resetCastingState();
        }
    }
}
