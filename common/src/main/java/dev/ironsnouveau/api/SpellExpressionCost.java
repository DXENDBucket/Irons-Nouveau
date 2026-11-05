package dev.ironsnouveau.api;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.LivingEntity;
/** One pricing contract for full native casts and reduced single-shot expressions. */
public interface SpellExpressionCost {
    default int manaCost(AbstractSpell spell,int level,LivingEntity caster){return Math.max(0,spell.getManaCost(level));}
    default int chantTicks(AbstractSpell spell,int level,LivingEntity caster,int nativeTicks){return nativeTicks;}
    default int cooldownShots(AbstractSpell spell,int level,LivingEntity caster){return dev.ironsnouveau.casting.RecastCooldowns.shots(spell,level,caster);}
}
