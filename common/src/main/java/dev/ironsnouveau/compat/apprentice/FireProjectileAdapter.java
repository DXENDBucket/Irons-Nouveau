package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.NativeCastAdapter;
import dev.ironsnouveau.casting.CastExecution;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import java.util.Set;
public final class FireProjectileAdapter implements NativeCastAdapter {
 private final boolean spear;
 public FireProjectileAdapter(boolean spear){this.spear=spear;}
 public boolean supportsMethod(AbstractSpellPart part){return dev.arsconflux.api.projectile.CarrierRegistry.of(part)!=null;}
 public Set<AbstractAugment> supportedAugments(){return spear?Set.of(AugmentAmplify.INSTANCE,AugmentDampen.INSTANCE,AugmentAccelerate.INSTANCE,AugmentDecelerate.INSTANCE,AugmentSplit.INSTANCE):Set.of(AugmentAmplify.INSTANCE,AugmentDampen.INSTANCE,AugmentAccelerate.INSTANCE,AugmentDecelerate.INSTANCE,AugmentSplit.INSTANCE,AugmentAOE.INSTANCE);}
 public CastExecution createExecution(ServerLevel world,LivingEntity caster){return new FireProjectileExecution(world,spear);}
}
