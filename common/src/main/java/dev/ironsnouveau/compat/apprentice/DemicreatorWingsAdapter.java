package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeWingsAccess;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.demicreatorwings.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

/** Native flight permissions and wing/core rendering, with a prepaid finite core lifetime. */
public final class DemicreatorWingsAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer actor) || actor.isPassenger()) return false;
        var data = Capabilities.getSpellDataOrNull(actor);
        if (data == null || data.get(CodexSpellStateTypeRegister.DEMICREATOR_WINGS_STATE).active
                || !ctx.spell().checkPreCastConditions(ctx.world(), ctx.level(), actor, new MagicData())) return false;
        var access = (ApprenticeWingsAccess) ctx.spell();
        int duration = EffectResources.ticks(access.ironsNouveau$duration(ctx.level(), ctx.caster()) * ctx.duration());
        var core = new DemicreatorWingsCoreEntity(EntityRegistry.DEMICREATOR_WINGS_CORE.get(), ctx.world(), actor,
                access.ironsNouveau$radius(ctx.level(), ctx.caster()), duration);
        core.setPos(actor.position());
        if (!EffectResources.spawnOnce(ctx.withExecutor(actor), core, duration)) return false;
        var wing = new DemicreatorWingsWingEntity(EntityRegistry.DEMICREATOR_WINGS_WING.get(), ctx.world(), actor);
        wing.setPos(actor.position());
        if (!EffectResources.spawnOnce(ctx.withExecutor(actor), wing, duration)) { core.discard(); return false; }
        data.edit(CodexSpellStateTypeRegister.DEMICREATOR_WINGS_STATE, state -> {
            state.active = true; state.coreEntityId = core.getId(); state.wingEntityId = wing.getId(); state.grantedFlight = false;
        });
        // The native player event strips only its granted flight when this core expires/disappears.
        DemicreatorWingsManager.ensureFlightGranted(actor);
        return true;
    }
}
