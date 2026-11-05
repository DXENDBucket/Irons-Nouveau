package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
public final class HolyChannelAdapter implements LocationSpellAdapter {
 public enum Kind { MENDING,CHARGE,RAY,IDOL }
 private final Kind kind;public HolyChannelAdapter(Kind kind){this.kind=kind;}
 public int manaCost(io.redspace.ironsspellbooks.api.spells.AbstractSpell spell,int level,net.minecraft.world.entity.LivingEntity caster){
  int cost=Math.max(0,spell.getManaCost(level));return kind==Kind.MENDING?jp.aquafactory.apprenticecodex.item.curios.craftsmansdelight.CraftsmansDelight.applyManaCostDiscount(cost,caster):cost;
 }
 public boolean applyAt(Resolution ctx,HitResult hit){
  Entity target=null;ExecutionAnchor anchor;
  if(kind==Kind.RAY&&hit instanceof EntityHitResult e&&!dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),e.getEntity())&&CombatTools.isValidCombatTarget(e.getEntity(),ctx.damageOwner())){
   target=e.getEntity();anchor=ExecutionAnchor.entity(ctx.executor()==null?ctx.caster():ctx.executor(),ExecutionAnchor.Basis.EYES,Vec3.ZERO);
  }else anchor=ApprenticeAnchors.beneficial(ctx,hit);
  if(anchor==null||!anchor.valid(ctx.world(),ctx.context())||(kind!=Kind.RAY&&anchor.entity()==null))return false;
  if(kind==Kind.RAY&&target==null){
   var pose=anchor.sample();var end=pose.origin().add(pose.direction().scale(48));
   if(!ctx.world().hasChunksAt(BlockPos.containing(pose.origin()),BlockPos.containing(end)))return false;
   var ray=RayGeometry.trace(ctx.world(),anchor.entity(),pose.origin(),end,1,e->e!=ctx.caster()&&e!=anchor.entity()&&e.isAlive()&&CombatTools.isValidCombatTarget(e,ctx.damageOwner())&&!dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),e));
   if(!(ray instanceof EntityHitResult entity))return false;target=entity.getEntity();
  }
  if(target!=null&&(target.level()!=ctx.world()||!ctx.world().hasChunkAt(target.blockPosition())||anchor.sample().origin().distanceTo(target.getBoundingBox().getCenter())>48))return false;
  int ticks=EffectResources.ticks(ctx.spell().getEffectiveCastTime(ctx.level(),kind==Kind.IDOL?anchor.entity():ctx.caster())*ctx.duration());
  var selected=ctx.withTarget(hit).withExecutor(anchor.entity());var driver=new HolyChannelExecution(selected,anchor,kind,target,ticks);
  if(!driver.prepare())return false;
  var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),ticks);
  return CastSessions.start(new CastSession(ctx.world(),selected.context(),plan,()->{var p=anchor.sample();return new CastAim(p.origin(),p.direction(),anchor.entity()==null?null:anchor.entity().getUUID());},driver,ignored->{})
   .billing(TriggerMana.of(selected.context()),true)); // Initial startup is paid by BridgeGlyph.
 }
}
