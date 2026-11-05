package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.TurretAccount;
import dev.ironsnouveau.casting.TriggerMana;
import dev.arsconflux.api.damage.NativeSpellDamage;
import dev.arsconflux.api.targeting.Allies;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import jp.aquafactory.apprenticecodex.spell.autoturret.AutoTurretEntity;
import jp.aquafactory.apprenticecodex.registry.SoundRegistry;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundSource;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.autoturret.AutoTurretEntity",remap=false)
public abstract class ApprenticeAutoTurretMixin implements TurretAccount {
 @Unique private TriggerMana ironsNouveau$account;
 @Shadow private int restockManaCost;
 @Shadow private int discardDelayTick;
 public TriggerMana ironsNouveau$account(){return ironsNouveau$account;}
 public void ironsNouveau$account(TriggerMana account){ironsNouveau$account=account;}
 @WrapMethod(method="tickOnServer",remap=false)
 private void ironsNouveau$targets(ServerLevel world,Operation<Void> original){dev.ironsnouveau.compat.apprentice.CelestialOrigin.run((Entity)(Object)this,()->original.call(world));}
 @WrapMethod(method="tryRestock",remap=false)
 private AutoTurretEntity.RestockResult ironsNouveau$restock(ServerPlayer player,Operation<AutoTurretEntity.RestockResult> original){
  if(ironsNouveau$account==null)return original.call(player);
  var turret=(AutoTurretEntity)(Object)this;
  if(turret.getOwner()!=player)return AutoTurretEntity.RestockResult.NOT_OWNER;
  if(turret.getRestBulletCount()>=turret.getInitialBulletCount())return AutoTurretEntity.RestockResult.NOT_NEEDED;
  boolean paid=ironsNouveau$account.triggerAmount(restockManaCost,()->{
   turret.setRestBulletCount(turret.getInitialBulletCount());discardDelayTick=-1;
   turret.level().playSound(null,turret.blockPosition(),SoundRegistry.VANILLA_HOLD_WEAPON.get(),SoundSource.PLAYERS,.7f,1.15f);
   ((ServerLevel)turret.level()).sendParticles(ParticleTypes.HAPPY_VILLAGER,turret.getX(),turret.getY()+.9,turret.getZ(),18,.35,.45,.35,.08);return true;
  });
  return paid?AutoTurretEntity.RestockResult.SUCCESS:AutoTurretEntity.RestockResult.INSUFFICIENT_MANA;
 }
 @Inject(method="fire",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$friendly(Entity target,ServerLevel world,LivingEntity owner,CallbackInfo ci){if(ironsNouveau$account!=null&&Allies.areAllies(ironsNouveau$account.caster(),target))ci.cancel();}
 @ModifyArg(method="fire",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;getDamageSource(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/damagesource/DamageSource;",remap=false),index=2,remap=false)
 private Entity ironsNouveau$source(Entity owner){var frame=NativeSpellDamage.context((Entity)(Object)this);return frame==null?owner:frame.damageOwner();}
}
