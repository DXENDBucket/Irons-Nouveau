package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.*;
import dev.arsconflux.api.projectile.ArsTrajectory;
import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.lightningarrow.LightningArrowEntity;
import jp.aquafactory.apprenticecodex.spell.skyedge.SkyEdgeProjectileEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;

public final class LightningProjectileExecution implements CastExecution {
    private final Projectile projectile;
    private ArsTrajectory motion;
    private EntityProjectileSpell carrier;
    private Vec3 previous,stoppedAt;
    private double distance;
    public LightningProjectileExecution(ServerLevel world,boolean arrow){
        projectile=arrow?new LightningArrowEntity(EntityRegistry.LIGHTNING_ARROW.get(),world):new SkyEdgeProjectileEntity(EntityRegistry.SKY_EDGE_PROJECTILE.get(),world);
    }
    public CastExecution withTrajectory(EntityProjectileSpell value){carrier=value;motion=new ArsTrajectory(projectile,value);return this;}
    public EntityProjectileSpell trajectory(){return carrier;}
    public boolean start(CastSession s){
        var spell=SpellRegistry.getSpell(s.plan().spellId());int level=s.plan().spellLevel();var aim=s.aim();
        var direction=aim.direction().lengthSqr()>1e-8?aim.direction():dev.arsconflux.api.execution.ExecutionAnchor.viewDirection(s.executor());
        if(projectile instanceof LightningArrowEntity arrow){
            arrow.launch(s.damageOwner(),aim.origin(),direction,64,((ApprenticeLightningArrowAccess)spell).ironsNouveau$damage(level,s.caster()));
            if(motion==null)((LightningArrowState)(Object)arrow).ironsNouveau$scaleSpeed(s.plan().modifiers().speedMultiplier());
        }else{
            var sword=(SkyEdgeProjectileEntity)projectile;sword.setOwner(s.damageOwner());sword.setPos(aim.origin());
            sword.setDamage(((ApprenticeSkyEdgeAccess)spell).ironsNouveau$damage(level,s.caster()));
            sword.setProjectileVelocity(direction,2.45*s.plan().modifiers().speedMultiplier());sword.setStandbyTicks(0);
        }
        dev.arsconflux.api.damage.NativeSpellDamage.bind(projectile,s.context());
        var state=(LightningProjectileState)projectile;state.ironsNouveau$session(s);
        if(motion==null)return s.world().addFreshEntity(projectile);
        boolean result=motion.start(s.world(),()->state.ironsNouveau$arsDriven(true),hit->s.activate(()->{
            if(!stopped())state.ironsNouveau$hit(hit);
            if(stopped()){stoppedAt=hit.getLocation();state.ironsNouveau$arsDriven(false);}return true;
        }));
        previous=projectile.position();return result;
    }
    private boolean stopped(){return projectile instanceof LightningArrowEntity arrow&&arrow.stopped();}
    public boolean tick(CastSession s){
        if(motion==null||stopped())return projectile.isRemoved();
        boolean done=motion.tick(s.world());
        if(projectile instanceof LightningArrowEntity){
            if(stopped()){
                projectile.setPos(stoppedAt);projectile.setDeltaMovement(Vec3.ZERO);
                var delta=stoppedAt.subtract(previous);double step=delta.length();distance+=step;
                var direction=step>1e-8?delta.scale(1/step):((LightningArrowEntity)projectile).flight().direction();
                ((LightningArrowState)projectile).ironsNouveau$flight(stoppedAt,direction,Math.max(.05,step),distance);
                return false;
            }
            var current=projectile.position();var movement=current.subtract(previous);double step=movement.length();distance+=step;
            var fallback=s.aim().direction();if(fallback.lengthSqr()<1e-8)fallback=dev.arsconflux.api.execution.ExecutionAnchor.viewDirection(s.executor());
            var direction=step>1e-8?movement.scale(1/step):fallback;
            ((LightningArrowState)projectile).ironsNouveau$flight(current,direction,Math.max(.05,step),distance);
            previous=current;
        }
        return done;
    }
    public Vec3 incomingDirection(){return motion==null?projectile.getDeltaMovement():motion.incomingDirection();}
    public void close(CastSession s,CastSession.EndReason reason){((LightningProjectileState)projectile).ironsNouveau$session(null);if(motion!=null)motion.close();else projectile.discard();}
}
