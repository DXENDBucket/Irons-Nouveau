package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.*;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.archermultiple.*;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import net.minecraft.world.phys.HitResult;
public final class ArcherMultipleAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution raw,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(raw,hit);if(anchor==null||anchor.entity()==null)return false;
  var ctx=raw.withTarget(hit).withExecutor(anchor.entity());var actor=anchor.entity();
  if(!ctx.world().getEntitiesOfClass(ArcherMultipleBowEntity.class,actor.getBoundingBox().inflate(8),e->!e.isRemoved()&&e.getOwner()==actor).isEmpty())return false;
  var access=(ApprenticeArcherAccess)ctx.spell();int count=access.ironsNouveau$count();int duration=EffectResources.ticks(((ArcherMultiple)ctx.spell()).getDuration()*ctx.duration());
  var target=CombatTools.findLookCombatTarget(actor,64,1);if(target!=null&&dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),target))target=null;var bows=new java.util.ArrayList<ArcherMultipleBowEntity>();
  for(int i=0;i<count;i++){
   var bow=new ArcherMultipleBowEntity(EntityRegistry.ARCHER_MULTIPLE_BOW.get(),ctx.world(),actor,i,count);
   CelestialOrigin.bind(bow,ctx,anchor);bow.setPriorityTarget(target);bow.setDamage(access.ironsNouveau$damage(ctx.level(),ctx.caster()));bow.setCombatOwnerUuid(ctx.damageOwner().getUUID());
   ((ApprenticeArcherBowAccess)bow).ironsNouveau$expiry(ctx.world().getGameTime()+duration);
   if(!EffectResources.spawnOnce(ctx,bow,duration)){bow.discard();bows.forEach(net.minecraft.world.entity.Entity::discard);return false;}bows.add(bow);
  }
  return !bows.isEmpty();
 }
}
