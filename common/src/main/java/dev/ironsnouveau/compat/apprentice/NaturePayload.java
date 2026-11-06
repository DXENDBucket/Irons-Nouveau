package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import dev.arsconflux.api.context.CastContext;
import dev.arsconflux.api.damage.NativeSpellDamage;
import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.arsconflux.api.school.*;
import net.minecraft.world.entity.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
/** Retain a permanent bloom's attribution after reloading, without expiring it when its owner logs out. */
public final class NaturePayload {
 private static final ThreadLocal<Entity> CURRENT=new ThreadLocal<>();
 private static final String KEY="irons_nouveau_nature";
 public static void bind(Entity entity,Resolution ctx,Vec3 origin){
  CelestialOrigin.bind(entity,ctx,ExecutionAnchor.position(origin,new Vec3(0,-1,0)));NativeSpellDamage.bind(entity,ctx.context());
  var tag=new net.minecraft.nbt.CompoundTag();tag.putUUID("caster",ctx.caster().getUUID());tag.putUUID("damage",ctx.damageOwner().getUUID());
  tag.putString("schools",SchoolDamage.current().toJson().toString());entity.getPersistentData().put(KEY,tag);
 }
 public static void run(Entity entity,Runnable action){
  if(!entity.getPersistentData().contains(KEY)||!(entity.level() instanceof ServerLevel world)){action.run();return;}
  var tag=entity.getPersistentData().getCompound(KEY);
  if(!(world.getEntity(tag.getUUID("caster")) instanceof LivingEntity caster)||!caster.isAlive()){action.run();return;}
  if(NativeSpellDamage.context(entity)==null){
   var owner=world.getEntity(tag.getUUID("damage"));var frame=CastContext.detached(caster,null,null).withDamageOwner(owner instanceof LivingEntity living?living:caster);
   SchoolWeights schools;try{schools=SchoolWeights.fromJson(com.google.gson.JsonParser.parseString(tag.getString("schools")).getAsJsonObject());}catch(RuntimeException e){schools=SchoolWeights.EMPTY;}
   NativeSpellDamage.bind(entity,frame,schools);
  }
  var previous=CURRENT.get();CURRENT.set(entity);try{CelestialOrigin.run(entity,action);}finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
 }
 public static boolean protects(Entity target){
  var payload=CURRENT.get();if(payload==null)return false;var frame=NativeSpellDamage.context(payload);
  // Keep native healing inversion for the caster; add Core ally providers for everyone else.
  return frame!=null&&target!=frame.caster()&&dev.arsconflux.api.targeting.Allies.areAllies(frame.caster(),target);
 }
 private NaturePayload(){}
}
