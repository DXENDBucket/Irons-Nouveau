package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeManaSlashAccess;
import dev.arsconflux.api.projectile.ArsTrajectory;
import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.manaslash.ManaSlashProjectileEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
public final class ManaSlashExecution implements CastExecution {
 private final ManaSlashProjectileEntity blade;private ArsTrajectory motion;private EntityProjectileSpell carrier;
 public ManaSlashExecution(ServerLevel world){blade=new ManaSlashProjectileEntity(EntityRegistry.MANA_SLASH_PROJECTILE.get(),world);}
 public CastExecution withTrajectory(EntityProjectileSpell value){carrier=value;motion=new ArsTrajectory(blade,value);return this;}
 public EntityProjectileSpell trajectory(){return carrier;}
 public boolean start(CastSession s){
  var spell=io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(s.plan().spellId());var access=(ApprenticeManaSlashAccess)spell;
  float damage=access.ironsNouveau$catalyst(s.caster()).map(stack->access.ironsNouveau$damage(s.plan().spellLevel(),s.caster(),stack)).orElseGet(()->Math.max(1,io.redspace.ironsspellbooks.api.util.Utils.getWeaponDamage(s.caster())*spell.getSpellPower(s.plan().spellLevel(),s.caster())/100f)*access.ironsNouveau$multiplier());
  blade.setOwner(s.damageOwner());blade.setPos(s.aim().origin());blade.shoot(s.aim().direction());blade.setDamage(damage);
  blade.setDeltaMovement(blade.getDeltaMovement().scale(s.plan().modifiers().speedMultiplier()));blade.setOldPosAndRot();
  dev.arsconflux.api.damage.NativeSpellDamage.bind(blade,s.context());var state=(ManaSlashState)(Object)blade;state.ironsNouveau$session(s);
  if(motion==null)return s.world().addFreshEntity(blade);
  return motion.start(s.world(),()->state.ironsNouveau$arsDriven(true),hit->s.activate(()->{state.ironsNouveau$hit(hit);return true;}));
 }
 public boolean tick(CastSession s){return motion==null?blade.isRemoved():motion.tick(s.world())||blade.isRemoved();}
 public Vec3 incomingDirection(){return motion==null?blade.getDeltaMovement():motion.incomingDirection();}
 public void close(CastSession s,CastSession.EndReason reason){((ManaSlashState)(Object)blade).ironsNouveau$session(null);if(motion!=null)motion.close();else blade.discard();}
}
