package dev.ironsnouveau.compat.apprentice;
import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import dev.arsconflux.api.projectile.ArsTrajectory;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.lunaraim.LunarAimArrowEntity;
import jp.aquafactory.apprenticecodex.spell.inscribeice.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.phys.*;
public final class IceProjectileExecution implements CastExecution {
    private final Projectile projectile;private ArsTrajectory motion;private EntityProjectileSpell carrier;private Vec3 burstPoint;
    public IceProjectileExecution(ServerLevel world,boolean lunar){projectile=lunar?new LunarAimArrowEntity(EntityRegistry.LUNAR_AIM_ARROW.get(),world):new InscribeIceDaggerEntity(EntityRegistry.INSCRIBE_ICE_DAGGER.get(),world);}
    public CastExecution withTrajectory(EntityProjectileSpell value){carrier=value;motion=new ArsTrajectory(projectile,value);return this;}
    public EntityProjectileSpell trajectory(){return carrier;}
    public boolean start(CastSession session){
        var spell=SpellRegistry.getSpell(session.plan().spellId());int level=session.plan().spellLevel();
        if(projectile instanceof LunarAimArrowEntity arrow){
            var target=jp.aquafactory.apprenticecodex.utility.CombatTools.findLookCombatTarget(session.executor(),128,1);
            arrow.launch(session.damageOwner(),session.aim().origin(),session.aim().direction(),((ApprenticeLunarAimAccess)spell).ironsNouveau$damage(level,session.caster()),
                (float)(2.5+dev.ironsnouveau.bridge.AugmentScaling.radius(session.plan().modifiers().aoe())),target);
            arrow.setDeltaMovement(arrow.getDeltaMovement().scale(session.plan().modifiers().speedMultiplier()));
        }else{
            var dagger=(InscribeIceDaggerEntity)projectile;dagger.setOwner(session.damageOwner());dagger.setPos(session.aim().origin());
            dagger.setDamage(((ApprenticeInscribeIceAccess)spell).ironsNouveau$damage(level,session.caster()));
            dagger.setBurstDamage(((InscribeIce)spell).getBurstDamage(level,session.caster()));
            dagger.setProjectileVelocity(session.aim().direction(),1.68*session.plan().modifiers().speedMultiplier());
        }
        dev.arsconflux.api.damage.NativeSpellDamage.bind(projectile,session.context());
        var state=(IceProjectileState)projectile;state.ironsNouveau$session(session);
        if(motion==null)return session.world().addFreshEntity(projectile);
        return motion.start(session.world(),()->state.ironsNouveau$arsDriven(true),hit->session.activate(()->{
            if(!bursting())state.ironsNouveau$hit(hit);
            if(bursting()){burstPoint=hit.getLocation();state.ironsNouveau$arsDriven(false);}return true;
        }));
    }
    private boolean bursting(){return projectile instanceof LunarAimArrowEntity arrow&&arrow.isBursting();}
    public boolean tick(CastSession session){
        if(bursting()||motion==null)return projectile.isRemoved();
        boolean done=motion.tick(session.world());
        if(bursting()){projectile.setPos(burstPoint==null?projectile.position():burstPoint);projectile.setDeltaMovement(Vec3.ZERO);return false;}
        ProjectileUtil.rotateTowardsMovement(projectile,1);return done;
    }
    public Vec3 incomingDirection(){return motion==null?projectile.getDeltaMovement():motion.incomingDirection();}
    public void close(CastSession session,CastSession.EndReason reason){((IceProjectileState)projectile).ironsNouveau$session(null);if(motion!=null)motion.close();else projectile.discard();}
}
