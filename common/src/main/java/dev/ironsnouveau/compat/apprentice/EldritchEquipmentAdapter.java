package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

/** Native equipment eligibility and follow-up staff events remain native, including Malum's optional bridge. */
public final class EldritchEquipmentAdapter implements LocationSpellAdapter {
    public enum Kind { PALETTE, ECHO, SOUL }
    private final Kind kind;
    public EldritchEquipmentAdapter(Kind kind) { this.kind = kind; }
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        // Native reception/echo consumption and Malum charge state are player-owned systems.
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer player)) return false;
        var data = new MagicData();
        try {
            if (!ctx.spell().isEnabled() || !ctx.spell().checkPreCastConditions(ctx.world(), ctx.level(), player, data)) return false;
            if (kind == Kind.SOUL) {
                return dev.ironsnouveau.platform.ApprenticeSoulRecovery.apply(ctx, player, data);
            }
            var effect = kind == Kind.PALETTE ? EffectRegistry.PALETTE_RECEPTION.get() : EffectRegistry.ECHO_SPELL.get();
            var before = dev.ironsnouveau.platform.Effects.snapshot(player, () -> effect);
            ctx.spell().onCast(ctx.world(), ctx.level(), player, CastSource.NONE, data);
            var after = dev.ironsnouveau.platform.Effects.snapshot(player, () -> effect);
            return after != null && !after.equals(before);
        } finally { data.resetAdditionalCastData(); data.resetCastingState(); }
    }
}
