package dev.ironsnouveau.compat.apprentice;

import com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell;
import dev.arsconflux.api.damage.NativeSpellDamage;
import dev.arsconflux.api.projectile.ArsTrajectory;
import dev.ironsnouveau.bridge.AugmentScaling;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.*;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.compoundphial.CompoundPhialProjectileEntity;
import jp.aquafactory.apprenticecodex.spell.extract.ExtractPotionProjectileEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.phys.Vec3;

public final class AlchemyProjectileExecution implements CastExecution,AlchemyTrajectory {
    private final Projectile projectile;
    private final boolean extracted;
    private EntityProjectileSpell carrier;
    private ArsTrajectory motion;
    public AlchemyProjectileExecution(ServerLevel world,boolean extracted) {
        this.extracted=extracted;
        projectile=extracted?new ExtractPotionProjectileEntity(EntityRegistry.EXTRACT_POTION_PROJECTILE.get(),world)
                :new CompoundPhialProjectileEntity(EntityRegistry.COMPOUND_PHIAL_PROJECTILE.get(),world);
    }
    public CastExecution withTrajectory(EntityProjectileSpell carrier){this.carrier=carrier;motion=new ArsTrajectory(projectile,carrier);return this;}
    public EntityProjectileSpell trajectory(){return carrier;}
    public boolean start(CastSession session) {
        var spell=SpellRegistry.getSpell(session.plan().spellId());var aim=session.aim();
        FlaskDose dose=null;
        if(extracted) {
            dose=FlaskDose.prepare(session.caster(),((ApprenticeExtractAccess)spell).ironsNouveau$amplifier(session.plan().spellLevel(),session.caster()));
            if(dose==null)return false;
            ((ExtractPotionProjectileEntity)projectile).setItem(dose.potion());
        } else {
            var values=(ApprenticePhialAccess)spell;var phial=(CompoundPhialProjectileEntity)projectile;
            phial.setDamage(values.ironsNouveau$damage(session.plan().spellLevel(),session.caster()));
            phial.setSplashRadius(values.ironsNouveau$radius(session.plan().spellLevel())+(float)AugmentScaling.radius(session.plan().modifiers().aoe()));
            phial.setPotionColorRandom(session.world());
        }
        projectile.setOwner(session.damageOwner());projectile.setPos(aim.origin());
        var direction=aim.direction();
        if(extracted) {
            float yaw=(float)Math.toDegrees(Math.atan2(-direction.x,direction.z));
            float pitch=(float)-Math.toDegrees(Math.atan2(direction.y,direction.horizontalDistance()));
            direction=Vec3.directionFromRotation(pitch-20,yaw);
        }
        projectile.shoot(direction.x,direction.y,direction.z,(float)((extracted?.5:1)*session.plan().modifiers().speedMultiplier()),extracted?1:0);
        ProjectileUtil.rotateTowardsMovement(projectile,1);projectile.setOldPosAndRot();
        var state=(AlchemyProjectileState)projectile;
        state.ironsNouveau$alchemy(new AlchemyBinding(session.context(),extracted,session));
        NativeSpellDamage.bind(projectile,session.context());
        boolean spawned=motion==null?session.world().addFreshEntity(projectile)
                :motion.start(session.world(),()->state.ironsNouveau$arsDriven(true),hit->session.activate(()->{state.ironsNouveau$hit(hit);return true;}));
        if(spawned&&dose!=null&&!dose.commit()){projectile.discard();return false;}
        return spawned;
    }
    public boolean tick(CastSession session){return motion==null?projectile.isRemoved():motion.tick(session.world());}
    public Vec3 incomingDirection(){return motion==null?projectile.getDeltaMovement():motion.incomingDirection();}
    public void close(CastSession session,CastSession.EndReason reason){((AlchemyProjectileState)projectile).ironsNouveau$session(null);if(motion!=null)motion.close();else projectile.discard();}
}
