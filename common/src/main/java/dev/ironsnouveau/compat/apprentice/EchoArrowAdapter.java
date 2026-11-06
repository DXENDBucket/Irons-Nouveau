package dev.ironsnouveau.compat.apprentice;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.*;
import dev.ironsnouveau.api.NativeCastAdapter;
import dev.ironsnouveau.casting.CastExecution;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import java.util.Set;

/** One native cast includes the initial arrow and its complete delayed volley. */
public final class EchoArrowAdapter implements NativeCastAdapter {
    public boolean supportsMethod(AbstractSpellPart part) { return dev.arsconflux.api.projectile.CarrierRegistry.of(part) != null; }
    public Set<AbstractAugment> supportedAugments() {
        return Set.of(AugmentAmplify.INSTANCE, AugmentDampen.INSTANCE, AugmentAccelerate.INSTANCE, AugmentDecelerate.INSTANCE, AugmentSplit.INSTANCE);
    }
    public CastExecution createExecution(ServerLevel world, LivingEntity caster) { return new EchoArrowExecution(world); }
    public int maxTicks(io.redspace.ironsspellbooks.api.spells.AbstractSpell spell, int level, LivingEntity caster, int carrierTicks) {
        int count = ((dev.ironsnouveau.mixin.ApprenticeEchoArrowAccess) spell).ironsNouveau$count(level, caster);
        return (int) Math.min(96000L, Math.max(200, carrierTicks) + 210L + count);
    }
}
