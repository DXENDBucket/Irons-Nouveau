package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.arsconflux.api.damage.NativeSpellDamage;
import dev.arsconflux.api.projectile.ImpactTriggers;
import dev.ironsnouveau.casting.CastSession;
import dev.ironsnouveau.compat.apprentice.ManaSlashState;
import jp.aquafactory.apprenticecodex.spell.manaslash.ManaSlashProjectileEntity;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;

@Pseudo
@Mixin(targets="jp.aquafactory.apprenticecodex.spell.manaslash.ManaSlashProjectileEntity",remap=false)
public abstract class ApprenticeManaSlashMixin extends Projectile implements ManaSlashState {
    @Unique private CastSession ironsNouveau$session;
    @Unique private boolean ironsNouveau$driven;
    @Shadow @Final private java.util.Set<Integer> victimIds;
    @Shadow private float getRadius(){throw new AssertionError();}
    @Shadow private void setRadius(float radius){throw new AssertionError();}
    @Shadow private void damageEntity(Entity target){throw new AssertionError();}
    protected ApprenticeManaSlashMixin(EntityType<? extends Projectile> type,Level world){super(type,world);}
    public CastSession ironsNouveau$session(){return ironsNouveau$session;}
    public void ironsNouveau$session(CastSession value){ironsNouveau$session=value;}
    public boolean ironsNouveau$arsDriven(){return ironsNouveau$driven;}
    public void ironsNouveau$arsDriven(boolean value){ironsNouveau$driven=value;}

    @WrapMethod(method={"tick","m_8119_"},remap=false)
    private void ironsNouveau$tick(Operation<Void> original){
        var s=ironsNouveau$session;
        if(level().isClientSide||s==null){original.call();return;}
        if(!s.activate(()->NativeSpellDamage.during(s.context(),()->{
            if(!ironsNouveau$driven){original.call();return true;}
            super.tick();
            if(tickCount>=20){discard();return true;}
            ((ManaSlashProjectileEntity)(Object)this).oldBB=getBoundingBox();
            setRadius(getRadius()+.45f);
            return true;
        })))discard();
    }
    @WrapMethod(method="damageEntity",remap=false)
    private void ironsNouveau$damage(Entity target,Operation<Void> original){
        var s=ironsNouveau$session;
        if(s==null){original.call(target);return;}
        if(!s.permitted()||target==s.executor()||dev.arsconflux.api.targeting.Allies.areAllies(s.caster(),target))return;
        var hit=new EntityHitResult(target);
        if(NativeSpellDamage.during(s.context(),()->ImpactTriggers.resolve(hit,ImpactTriggers.Policy.ENTITY_DAMAGE,()->original.call(target))))s.impact(hit);
    }
    @WrapMethod(method={"onHitBlock","m_8060_"},remap=false)
    private void ironsNouveau$block(BlockHitResult hit,Operation<Void> original){original.call(hit);if(ironsNouveau$session!=null)ironsNouveau$session.impact(hit);}
    public void ironsNouveau$hit(HitResult hit){
        if(hit instanceof EntityHitResult e){
            var target=jp.aquafactory.apprenticecodex.utility.CombatTools.resolutePartEntity(e.getEntity());
            if(jp.aquafactory.apprenticecodex.utility.CombatTools.isValidCombatTarget(target,getOwner())&&victimIds.add(target.getId()))damageEntity(target);
        }else if(hit instanceof BlockHitResult)super.onHit(hit);
    }
}
