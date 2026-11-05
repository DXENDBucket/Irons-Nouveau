package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.casting.EffectResources;
import jp.aquafactory.apprenticecodex.spell.fieldoverseer.FieldOverseerStaffEntity;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.*;
import org.spongepowered.asm.mixin.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.fieldoverseer.FieldOverseerStaffEntity",remap=false)
public abstract class ApprenticeFieldStaffMixin implements FieldStaffState {
 @Shadow private long expirationGameTime;
 @Shadow @Final private static EntityDataAccessor<Float> CURRENT_MANA;
 @Shadow private void spawnManaTransferParticles(ServerLevel world,ServerPlayer player){throw new AssertionError();}
 public long ironsNouveau$expiry(){return expirationGameTime;}
 @WrapMethod(method="tickServer",remap=false)
 private void ironsNouveau$tick(ServerLevel world,Operation<Void> original){
  var staff=(FieldOverseerStaffEntity)(Object)this;
  if(FieldOverseerSupport.managed(staff))EffectResources.children(staff,1,()->original.call(world));else original.call(world);
 }
 @WrapMethod(method="transferOwnerMana",remap=false)
 private void ironsNouveau$refill(ServerLevel world,Operation<Void> original){
  var staff=(FieldOverseerStaffEntity)(Object)this;
  if(!FieldOverseerSupport.managed(staff)){original.call(world);return;}
  if(staff.tickCount%5!=0)return;var owner=staff.getSummoner();
  double range=owner instanceof ServerPlayer&&jp.aquafactory.apprenticecodex.item.curios.monarchbondcharm.MonarchBondCharm.isEquippedBy((net.minecraft.world.entity.LivingEntity)owner)?1024:64;
  if(owner==null||owner.level()!=world||owner.distanceToSqr(staff)>range)return;
  int amount=FieldOverseerSupport.transfer(staff);
  if(amount>0){staff.getEntityData().set(CURRENT_MANA,Math.min(staff.getMaxStaffMana(),staff.getCurrentMana()+amount));if(owner instanceof ServerPlayer player)spawnManaTransferParticles(world,player);}
 }
}
