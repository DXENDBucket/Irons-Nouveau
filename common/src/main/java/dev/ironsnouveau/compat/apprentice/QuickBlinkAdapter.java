package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import jp.aquafactory.apprenticecodex.spell.quickblink.QuickBlinkRuntime;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;

/** One native synchronized dash; the native burst cooldown is divided across its uses. */
public final class QuickBlinkAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer actor) || actor.isPassenger()
                || !ctx.spell().checkPreCastConditions(ctx.world(), ctx.level(), actor, new MagicData())) return false;
        QuickBlinkRuntime.begin(actor, 5);
        return QuickBlinkRuntime.active(actor);
    }
    public int cooldownShots(AbstractSpell spell, int level, LivingEntity caster) {
        return Math.max(1, spell.getRecastCount(level, caster));
    }
}
