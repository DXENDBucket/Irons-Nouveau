package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.TriggerMana;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.automagnet.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

/** Native manager owns toggling, crouch modes, familiar recreation and pickup rules. */
public final class AutoMagnetAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer actor)) return false;
        var data = Capabilities.getSpellDataOrNull(actor);
        if (data == null) return false;
        ctx.spell().onCast(ctx.world(), ctx.level(), actor, CastSource.NONE, new MagicData());
        var state = data.get(CodexSpellStateTypeRegister.AUTO_MAGNET_STATE);
        // Native toggle returns false when successfully turning OFF. This is not a failed trigger.
        if (!state.active) return true;
        var familiar = state.getFamiliarUuid() == null ? null : ctx.world().getEntity(state.getFamiliarUuid());
        if (!(familiar instanceof AutoMagnetFamiliarEntity) || !(familiar instanceof AutoMagnetBilling.Access access)
                || familiar.isRemoved()) {
            AutoMagnetFamiliarManager.deactivate(actor);
            return false;
        }
        AutoMagnetBilling.bind(actor, access, TriggerMana.of(ctx.context()), ctx.level());
        return true;
    }
}
