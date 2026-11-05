package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.IceProjectileState;
import dev.ironsnouveau.casting.CastSession;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.arsconflux.api.projectile.ImpactTriggers;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets={"jp.aquafactory.apprenticecodex.spell.inscribeice.InscribeIceDaggerEntity","jp.aquafactory.apprenticecodex.spell.lunaraim.LunarAimArrowEntity","jp.aquafactory.apprenticecodex.spell.featherrush.FeatherRushProjectileEntity"},remap=false)
public abstract class ApprenticeIceProjectileMixin extends Projectile implements IceProjectileState {
    @Unique private CastSession ironsNouveau$session;
    @Unique private boolean ironsNouveau$driven;
    protected ApprenticeIceProjectileMixin(EntityType<? extends Projectile> type,Level level){super(type,level);}
    public CastSession ironsNouveau$session(){return ironsNouveau$session;}
    public void ironsNouveau$session(CastSession value){ironsNouveau$session=value;}
    public boolean ironsNouveau$arsDriven(){return ironsNouveau$driven;}
    public void ironsNouveau$arsDriven(boolean value){ironsNouveau$driven=value;}
    public void ironsNouveau$hit(HitResult hit){super.onHit(hit);}
    @WrapMethod(method={"tick","m_8119_"},remap=false)
    private void ironsNouveau$tick(Operation<Void> original){
        // Native client branches already move once and emit their complete trail/burst effects.
        if(level().isClientSide||ironsNouveau$session==null){original.call();return;}
        if(ironsNouveau$driven){super.tick();return;}
        if(!ironsNouveau$session.activate(()->{original.call();return true;}))discard();
    }
    @WrapMethod(method={"onHitEntity","m_5790_"},remap=false)
    private void ironsNouveau$entity(EntityHitResult hit,Operation<Void> original){
        var session=ironsNouveau$session;if(session==null){dev.ironsnouveau.compat.apprentice.CelestialOrigin.run(this,()->original.call(hit));return;}
        if(!session.permitted()||dev.arsconflux.api.targeting.Allies.areAllies(session.caster(),hit.getEntity()))return;
        if(ImpactTriggers.resolve(hit,ImpactTriggers.Policy.ENTITY_DAMAGE,()->original.call(hit)))session.impact(hit);
    }
    @WrapMethod(method={"onHitBlock","m_8060_"},remap=false)
    private void ironsNouveau$block(BlockHitResult hit,Operation<Void> original){
        var session=ironsNouveau$session;
        // Ars owns collision decisions; the native dagger's launch-only wall grace must not erase an Ars impact.
        int age=tickCount;if(session!=null&&ironsNouveau$driven)tickCount=Math.max(5,age);
        try{original.call(hit);}finally{tickCount=age;}
        if(session!=null)session.impact(hit);
    }
}
