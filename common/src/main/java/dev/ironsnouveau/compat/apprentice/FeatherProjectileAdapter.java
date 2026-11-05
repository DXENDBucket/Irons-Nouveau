package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.NativeCastAdapter;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeFeatherAccess;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.*;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import java.util.Set;
/** One feather pays one native pulse; chant/cooldown are shared across the native volley. */
public final class FeatherProjectileAdapter implements NativeCastAdapter {
 public boolean supportsMethod(AbstractSpellPart part){return dev.arsconflux.api.projectile.CarrierRegistry.of(part)!=null;}
 public Set<AbstractAugment> supportedAugments(){return Set.of(AugmentAmplify.INSTANCE,AugmentDampen.INSTANCE,AugmentAccelerate.INSTANCE,AugmentDecelerate.INSTANCE,AugmentSplit.INSTANCE);}
 public CastExecution createExecution(ServerLevel world,LivingEntity caster){return new FeatherProjectileExecution(world);}
 public int cooldownShots(AbstractSpell spell,int level,LivingEntity caster){return Math.max(1,Math.round(spell.getCastTime(level)*((ApprenticeFeatherAccess)spell).ironsNouveau$rpm(level,caster)/1200f));}
 public int chantTicks(AbstractSpell spell,int level,LivingEntity caster,int nativeTicks){return RecastCooldowns.perShot(nativeTicks,cooldownShots(spell,level,caster));}
}
