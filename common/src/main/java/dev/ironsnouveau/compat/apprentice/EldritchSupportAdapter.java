package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeDeepSensorAccess;
import dev.ironsnouveau.platform.Effects;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

/** Observation packets and wing input/physics remain owned by the native player lifecycle. */
public final class EldritchSupportAdapter implements LocationSpellAdapter {
    private final boolean wings;
    public EldritchSupportAdapter(boolean wings) { this.wings = wings; }

    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer recipient)
                || Capabilities.getSpellDataOrNull(recipient) == null) return false;
        if (!wings) {
            // Strength comes from the payer, while observations are centred on the recipient.
            int ticks = EffectResources.ticks(((ApprenticeDeepSensorAccess) ctx.spell())
                    .ironsNouveau$duration(ctx.level(), ctx.caster()) * ctx.duration());
            return recipient.addEffect(Effects.create(() -> EffectRegistry.SENSE_SENSOR.get(), ticks, 0, false, false, true));
        }
        var data = new MagicData();
        if (!ctx.spell().checkPreCastConditions(ctx.world(), ctx.level(), recipient, data)) return false;
        ctx.spell().onCast(ctx.world(), ctx.level(), recipient, CastSource.NONE, data);
        return true;
    }
}
