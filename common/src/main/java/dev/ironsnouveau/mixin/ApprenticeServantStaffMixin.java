package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.arsconflux.api.resource.ResourceCharge;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.compat.apprentice.ServantGazeSupport;
import jp.aquafactory.apprenticecodex.spell.servantgaze.ServantGazeStaffEntity;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import java.util.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.servantgaze.ServantGazeStaffEntity",remap=false)
public abstract class ApprenticeServantStaffMixin {
    @Shadow private double radius;
    @Shadow private int attackManaCost;
    @Shadow private int attackSetTick;
    @Shadow @Final private List<Vec3> pendingTargets;
    @Shadow @Final private static EntityDataAccessor<Boolean> SHOOTING;
    @Shadow private boolean hasLineOfSight(ServerLevel world,LivingEntity target){throw new AssertionError();}
    @WrapMethod(method="tickOnServer",remap=false)
    private void ironsNouveau$children(ServerLevel world,Operation<Void> original){
        var staff=(ServantGazeStaffEntity)(Object)this;
        if(ServantGazeSupport.managed(staff))EffectResources.prepaidChildren(staff,1200,()->original.call(world));
        else original.call(world);
    }
    @WrapMethod(method="selectTargets",remap=false)
    private void ironsNouveau$targets(ServerLevel world,ServerPlayer actor,Operation<Void> original){
        var staff=(ServantGazeStaffEntity)(Object)this;
        if(!ServantGazeSupport.managed(staff)){original.call(world,actor);return;}
        var account=EffectResources.account(staff);if(account==null)return;
        var caster=ServantGazeSupport.damageOwner(staff,actor);
        // Preserve native health-first selection, three shots and 40-tick intervals, changing only payment/attribution.
        var targets=world.getEntitiesOfClass(LivingEntity.class,staff.getBoundingBox().inflate(radius),target->
            target!=actor && target!=caster && target.isAlive() && staff.distanceToSqr(target)<=radius*radius
            && CombatTools.canBeHostileToMe(target,actor) && CombatTools.isValidCombatTarget(target,caster)
            && hasLineOfSight(world,target));
        targets.sort(Comparator.comparingDouble(LivingEntity::getHealth).reversed().thenComparingInt(Entity::getId));
        for(var target:targets){
            if(pendingTargets.size()>=3 || !new ResourceCharge(account,attackManaCost).trigger(()->{pendingTargets.add(target.getEyePosition());return true;}))break;
        }
        if(!pendingTargets.isEmpty()){attackSetTick=0;staff.getEntityData().set(SHOOTING,true);}
    }
    @ModifyArg(method="firePendingShot",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/spell/servantgaze/ServantGazeProjectileEntity;<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;F)V",remap=false),index=2,remap=false)
    private LivingEntity ironsNouveau$owner(LivingEntity actor){
        var staff=(ServantGazeStaffEntity)(Object)this;
        return ServantGazeSupport.managed(staff)?ServantGazeSupport.damageOwner(staff,actor):actor;
    }
    @WrapMethod(method="onAntiMagic",remap=false)
    private void ironsNouveau$cancel(MagicData data,Operation<Void> original){
        var staff=(ServantGazeStaffEntity)(Object)this;
        if(ServantGazeSupport.managed(staff))((ApprenticeServantStaffAccess)staff).ironsNouveau$discard();
        else original.call(data);
    }
}
