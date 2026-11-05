package dev.ironsnouveau.api;

import com.hollingsworth.arsnouveau.api.spell.AbstractAugment;
import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import dev.ironsnouveau.casting.CastExecution;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import java.util.Set;

/** Form selection depends on execution capabilities, not on an entity/projectile superclass. */
public interface NativeCastAdapter {
    default int manaCost(io.redspace.ironsspellbooks.api.spells.AbstractSpell spell,int level,LivingEntity caster){return Math.max(0,spell.getManaCost(level));}
    default int chantTicks(io.redspace.ironsspellbooks.api.spells.AbstractSpell spell,int level,LivingEntity caster,int nativeTicks){return nativeTicks;}
    default int cooldownShots(io.redspace.ironsspellbooks.api.spells.AbstractSpell spell,int level,LivingEntity caster){return dev.ironsnouveau.casting.RecastCooldowns.shots(spell,level,caster);}
    boolean supportsMethod(AbstractSpellPart method);
    Set<AbstractAugment> supportedAugments();
    CastExecution createExecution(ServerLevel world, LivingEntity caster);
}
