package dev.ironsnouveau.compat.apprentice;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.augment.*;
import dev.ironsnouveau.api.*;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.HitResult;
import java.util.Set;
public final class ManaSlashAdapter implements LocationSpellAdapter,NativeCastAdapter {
 public boolean supportsMethod(AbstractSpellPart part){return dev.arsconflux.api.projectile.CarrierRegistry.of(part)!=null;}
 public Set<AbstractAugment> supportedAugments(){return Set.of(AugmentAmplify.INSTANCE,AugmentDampen.INSTANCE,AugmentAccelerate.INSTANCE,AugmentDecelerate.INSTANCE,AugmentSplit.INSTANCE);}
 public CastExecution createExecution(ServerLevel world,LivingEntity caster){return new ManaSlashExecution(world);}
 public boolean applyAt(Resolution ctx,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(ctx,hit);if(anchor==null)return false;var frame=ctx.withTarget(hit).withExecutor(anchor.entity());
  var pose=anchor.sample();var origin=anchor.entity()==null?pose.origin():pose.origin().add(pose.direction().scale(.35));
  var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),20);
  return CastSessions.start(new CastSession(ctx.world(),frame.context(),plan,()->new CastAim(origin,pose.direction(),null),new ManaSlashExecution(ctx.world()),ignored->{}).billing(null,false));
 }
}
