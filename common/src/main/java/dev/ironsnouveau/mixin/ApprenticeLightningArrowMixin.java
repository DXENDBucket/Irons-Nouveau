package dev.ironsnouveau.mixin;

import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.casting.CastSession;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import jp.aquafactory.apprenticecodex.spell.lightningarrow.*;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import jp.aquafactory.apprenticecodex.network.Networks;
import jp.aquafactory.apprenticecodex.network.packet.LightningArrowImpactPacket;
import net.minecraft.world.entity.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.lightningarrow.LightningArrowEntity",remap=false)
public abstract class ApprenticeLightningArrowMixin extends Projectile implements LightningArrowState {
    @Shadow @Final private static EntityDataAccessor<CompoundTag> FLIGHT;
    @Shadow @Final private static EntityDataAccessor<Float> DISTANCE;
    @Shadow @Final private static EntityDataAccessor<Integer> STOP_TICKS;
    @Shadow @Final private java.util.Set<java.util.UUID> hitTargets;
    @Shadow private float damage;
    @Shadow private void stop(){throw new AssertionError();}
    @Unique private CastSession ironsNouveau$session;
    @Unique private boolean ironsNouveau$driven;
    protected ApprenticeLightningArrowMixin(EntityType<? extends Projectile> type,Level world){super(type,world);}
    public CastSession ironsNouveau$session(){return ironsNouveau$session;}
    public void ironsNouveau$session(CastSession value){ironsNouveau$session=value;}
    public boolean ironsNouveau$arsDriven(){return ironsNouveau$driven;}
    public void ironsNouveau$arsDriven(boolean value){ironsNouveau$driven=value;}
    public void ironsNouveau$scaleSpeed(double multiplier){
        var flight=((LightningArrowEntity)(Object)this).flight();
        entityData.set(FLIGHT,new LightningArrowFlight(flight.origin(),flight.direction(),Math.max(.05,flight.speed()*multiplier),flight.range(),flight.seed()).encode());
        setDeltaMovement(flight.direction().scale(Math.max(.05,flight.speed()*multiplier)));
    }
    public void ironsNouveau$flight(Vec3 position,Vec3 direction,double speed,double distance){
        var old=((LightningArrowEntity)(Object)this).flight();
        entityData.set(FLIGHT,new LightningArrowFlight(position.subtract(direction.scale(distance)),direction,speed,Math.max(64,distance+20),old.seed()).encode());
        entityData.set(DISTANCE,(float)distance);
    }
    @WrapMethod(method={"tick","m_8119_"},remap=false)
    private void ironsNouveau$tick(Operation<Void> original){
        if(level().isClientSide||ironsNouveau$session==null){original.call();return;}
        if(ironsNouveau$driven){super.tick();return;}
        if(!ironsNouveau$session.activate(()->{original.call();return true;}))discard();
    }
    @Group(name="lightningArrowDamage", min=1, max=1)
    @WrapOperation(method={"tick","m_8119_"},at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;applyDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;Lio/redspace/ironsspellbooks/api/spells/SchoolType;Ljp/aquafactory/apprenticecodex/utility/CombatTools$KnockbackTypes;)Z"),remap=false,require=0)
    private boolean ironsNouveau$legacyHit(Entity target, float amount, DamageSource source,
            io.redspace.ironsspellbooks.api.spells.SchoolType school, CombatTools.KnockbackTypes knockback, Operation<Boolean> original) {
        return ironsNouveau$recordHit(target, original.call(target, amount, source, school, knockback));
    }
    @Group(name="lightningArrowDamage", min=1, max=1)
    @WrapOperation(method={"tick","m_8119_"},at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;applySpellDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Ljp/aquafactory/apprenticecodex/utility/CombatTools$KnockbackTypes;)Z"),remap=false,require=0)
    private boolean ironsNouveau$spellHit(Entity target, float amount, DamageSource source,
            AbstractSpell spell, CombatTools.KnockbackTypes knockback, Operation<Boolean> original) {
        return ironsNouveau$recordHit(target, original.call(target, amount, source, spell, knockback));
    }
    @Unique
    private boolean ironsNouveau$recordHit(Entity target, boolean applied) {
        if (applied && ironsNouveau$session != null) ironsNouveau$session.impact(new EntityHitResult(target));
        return applied;
    }
    @WrapOperation(method={"tick","m_8119_"},at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/spell/lightningarrow/LightningArrowEntity;stop()V"),remap=false)
    private void ironsNouveau$nativeStop(LightningArrowEntity arrow,Operation<Void> original){
        original.call(arrow);
        var s=ironsNouveau$session;if(s==null)return;
        var direction=arrow.flight().direction();var point=position();
        var hit=level().clip(new net.minecraft.world.level.ClipContext(point.subtract(direction.scale(.05)),point.add(direction.scale(.05)),net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,this));
        // Only physical stops resume effects. Range expiry and anti-magic do not fabricate block hits.
        if(hit.getType()==HitResult.Type.BLOCK)s.impact(hit);
    }
    public void ironsNouveau$hit(HitResult hit){
        var s=ironsNouveau$session;if(s==null||!s.permitted()||!(level() instanceof ServerLevel world))return;
        Vec3 direction=s.execution().incomingDirection();if(direction.lengthSqr()<1e-8)direction=getDeltaMovement().normalize();
        if(hit instanceof EntityHitResult e){
            var target=CombatTools.resolutePartEntity(e.getEntity());
            if(!CombatTools.isValidCombatTarget(target,s.damageOwner())||dev.arsconflux.api.targeting.Allies.areAllies(s.caster(),target)||!hitTargets.add(target.getUUID()))return;
            boolean applied=ApprenticeCombat.applyDamage(target,damage,CombatTools.getDamageSource(world,this,s.damageOwner(),jp.aquafactory.apprenticecodex.damage.DamageTypes.LIGHTNING_ARROW),
                    jp.aquafactory.apprenticecodex.registry.SpellRegistry.LIGHTNING_ARROW.get());
            Networks.sendToPlayersNear(world,hit.getLocation(),96,new LightningArrowImpactPacket(hit.getLocation(),direction,false));
            world.playSound(null,hit.getLocation().x,hit.getLocation().y,hit.getLocation().z,io.redspace.ironsspellbooks.registries.SoundRegistry.SMALL_LIGHTNING_STRIKE.get(),net.minecraft.sounds.SoundSource.PLAYERS,1,1);
            if(applied)s.impact(hit);
        }else if(hit instanceof BlockHitResult){
            stop();Networks.sendToPlayersNear(world,hit.getLocation(),96,new LightningArrowImpactPacket(hit.getLocation(),direction,true));s.impact(hit);
        }
    }
}
