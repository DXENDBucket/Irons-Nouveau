package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.ApprenticePocketAccess;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.tamerspocket.TamersPocket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
import net.minecraft.world.entity.LivingEntity;
/** Stored pets remain native permanent player data; never give them an effect-resource expiry. */
public final class TamersPocketAdapter implements LocationSpellAdapter {
 private static final ThreadLocal<Vec3> DEPLOY=new ThreadLocal<>();
 public static Vec3 deployment(){return DEPLOY.get();}
 public boolean applyAt(Resolution ctx,HitResult hit){
  if(!(ctx.caster() instanceof ServerPlayer owner))return false;
  var data=Capabilities.getSpellDataOrNull(owner);if(data==null)return false;
  var access=(ApprenticePocketAccess)ctx.spell();var state=data.get(CodexSpellStateTypeRegister.TAMERS_POCKET_STATE);int before=state.getStoredPetCount();
  LivingEntity target=null;boolean self=hit instanceof EntityHitResult e&&e.getEntity()==owner;
  if(hit instanceof EntityHitResult selected&&!self){
   if(!(selected.getEntity() instanceof LivingEntity pet)||!ApprenticePocketAccess.ironsNouveau$owned(pet,owner)||!pet.isAlive())return false;target=pet;
  }else if(self)target=access.ironsNouveau$look(owner);
  if(target!=null)access.ironsNouveau$withdraw(owner,java.util.List.of(target.getUUID()));
  else if(before==0){
   if(!self)return false;var pets=access.ironsNouveau$nearby(ctx.world(),owner);if(pets.isEmpty())return false;
   access.ironsNouveau$withdraw(owner,pets.stream().map(LivingEntity::getUUID).toList());
  }else{
   Vec3 old=DEPLOY.get();if(!self)DEPLOY.set(hit.getLocation());
   try{var positions=access.ironsNouveau$positions(owner,before);if(positions.isEmpty())return false;access.ironsNouveau$deploy(ctx.world(),owner,positions);}
   finally{if(old==null)DEPLOY.remove();else DEPLOY.set(old);}
  }
  return data.get(CodexSpellStateTypeRegister.TAMERS_POCKET_STATE).getStoredPetCount()!=before;
 }
}
