package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.NativeCastAdapter;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.config.SpellLevelConfig;
import dev.ironsnouveau.mixin.ApprenticeSkyEdgeAccess;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.*;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import java.util.Set;

public final class LightningProjectileAdapter implements NativeCastAdapter {
    private final boolean arrow;
    public LightningProjectileAdapter(boolean arrow){this.arrow=arrow;}
    public boolean supportsMethod(AbstractSpellPart part){return dev.arsconflux.api.projectile.CarrierRegistry.of(part)!=null;}
    public Set<AbstractAugment> supportedAugments(){return Set.of(AugmentAmplify.INSTANCE,AugmentDampen.INSTANCE,AugmentAccelerate.INSTANCE,AugmentDecelerate.INSTANCE,AugmentSplit.INSTANCE);}
    public CastExecution createExecution(ServerLevel world,LivingEntity caster){return new LightningProjectileExecution(world,arrow);}
    private int divisor(int configured,AbstractSpell spell,int level,LivingEntity caster){
        return Math.max(1,configured>0?configured:((ApprenticeSkyEdgeAccess)spell).ironsNouveau$count(level,caster));
    }
    public int manaCost(AbstractSpell spell,int level,LivingEntity caster){return arrow?spell.getManaCost(level):RecastCooldowns.perShot(spell.getManaCost(level),divisor(SpellLevelConfig.SKY_SHOT_MANA_DIVISOR.get(),spell,level,caster));}
    public int chantTicks(AbstractSpell spell,int level,LivingEntity caster,int nativeTicks){return arrow?nativeTicks:RecastCooldowns.perShot(nativeTicks,divisor(SpellLevelConfig.SKY_SHOT_CHANT_DIVISOR.get(),spell,level,caster));}
    public int cooldownShots(AbstractSpell spell,int level,LivingEntity caster){return arrow?1:divisor(SpellLevelConfig.SKY_SHOT_COOLDOWN_DIVISOR.get(),spell,level,caster);}
}
