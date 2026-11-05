package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeMantisAccess;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.mantisleap.MantisLeap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

/** Native arc movement, safe landing, slash animation and post-leap protection. */
public final class MantisLeapAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer actor) || actor.isPassenger()) return false;
        var data = Capabilities.getSpellDataOrNull(actor);
        if (data == null) return false;
        var state = data.get(CodexSpellStateTypeRegister.MANTIS_LEAP_STATE);
        if (state.totalTicks > 0) return false;
        var spell = (MantisLeap) ctx.spell();
        var magic = new MagicData();
        final jp.aquafactory.apprenticecodex.spell.mantisleap.MantisLeapBladeEntity[] made = {null};
        boolean ok = EffectResources.paidChildren(ctx.withExecutor(actor), 200, () -> {
            var blade = spell.onCastNoWeapon(ctx.world(), ctx.level(), actor, magic);
            made[0] = blade;
            if (blade.isRemoved() || ctx.world().getEntity(blade.getId()) != blade) return false;
            blade.setCombatOwnerUuid(ctx.damageOwner().getUUID());
            blade.setDamage(((ApprenticeMantisAccess) spell).ironsNouveau$damage(ctx.level(), ctx.caster()));
            spell.onCastCompleteWithWeapon(ctx.world(), ctx.level(), actor, magic, false, blade);
            return true;
        });
        if (!ok) { if (made[0] != null) made[0].discard(); return false; }
        if (state.totalTicks > 0) dev.ironsnouveau.platform.ApprenticeClientCast.send(actor, spell, ctx.level());
        return true;
    }
}
