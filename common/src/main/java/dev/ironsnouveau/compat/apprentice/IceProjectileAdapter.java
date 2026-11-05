package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.NativeCastAdapter;
import dev.ironsnouveau.casting.CastExecution;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import java.util.Set;
public final class IceProjectileAdapter implements NativeCastAdapter {
    private final boolean lunar;
    public IceProjectileAdapter(boolean lunar){this.lunar=lunar;}
    public boolean supportsMethod(AbstractSpellPart part){return dev.arsconflux.api.projectile.CarrierRegistry.of(part)!=null;}
    public Set<AbstractAugment> supportedAugments(){return lunar?Set.of(AugmentAmplify.INSTANCE,AugmentDampen.INSTANCE,AugmentAccelerate.INSTANCE,AugmentDecelerate.INSTANCE,AugmentSplit.INSTANCE,AugmentAOE.INSTANCE)
        :Set.of(AugmentAmplify.INSTANCE,AugmentDampen.INSTANCE,AugmentAccelerate.INSTANCE,AugmentDecelerate.INSTANCE,AugmentSplit.INSTANCE);}
    public CastExecution createExecution(ServerLevel world,LivingEntity caster){return new IceProjectileExecution(world,lunar);}
    private int count(AbstractSpell spell,int level,LivingEntity caster){return lunar?4:((jp.aquafactory.apprenticecodex.spell.inscribeice.InscribeIce)spell).getProjectileCount(level,caster);}
    private int divisor(int configured,AbstractSpell spell,int level,LivingEntity caster){return Math.max(1,configured>0?configured:count(spell,level,caster));}
    public int manaCost(AbstractSpell spell,int level,LivingEntity caster){return dev.ironsnouveau.casting.RecastCooldowns.perShot(spell.getManaCost(level),divisor(dev.ironsnouveau.config.SpellLevelConfig.ICE_SHOT_MANA_DIVISOR.get(),spell,level,caster));}
    public int chantTicks(AbstractSpell spell,int level,LivingEntity caster,int nativeTicks){return dev.ironsnouveau.casting.RecastCooldowns.perShot(nativeTicks,divisor(dev.ironsnouveau.config.SpellLevelConfig.ICE_SHOT_CHANT_DIVISOR.get(),spell,level,caster));}
    public int cooldownShots(AbstractSpell spell,int level,LivingEntity caster){return divisor(dev.ironsnouveau.config.SpellLevelConfig.ICE_SHOT_COOLDOWN_DIVISOR.get(),spell,level,caster);}
}
