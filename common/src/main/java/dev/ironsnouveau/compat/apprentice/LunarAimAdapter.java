package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeLunarAimAccess;
import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.arsconflux.api.damage.NativeSpellDamage;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.lunaraim.LunarAimArrowEntity;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
public final class LunarAimAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx,HitResult hit){
        Entity target=hit instanceof EntityHitResult e?e.getEntity():null;
        boolean enemy=target!=null&&CombatTools.isValidCombatTarget(target,ctx.damageOwner());
        var anchor=enemy?ExecutionAnchor.entity(ctx.executor(),ExecutionAnchor.Basis.EYES,Vec3.ZERO)
            :ExecutionAnchor.beneficial(ctx.withTarget(hit).context(),ExecutionAnchor.Basis.EYES,Vec3.ZERO);
        if(anchor==null||!anchor.present(ctx.world()))return false;
        var pose=anchor.sample();
        if(!enemy)target=anchor.entity()==null?null:CombatTools.findLookCombatTarget(anchor.entity(),128,1);
        var origin=anchor.entity()==null?pose.origin():pose.origin().add(pose.direction()).add(0,-.4,0);
        var direction=enemy?target.getBoundingBox().getCenter().subtract(origin).normalize():pose.direction();
        boolean spawned=false;var spell=(ApprenticeLunarAimAccess)ctx.spell();
        for(int i=0;i<4;i++){
            var arrow=new LunarAimArrowEntity(EntityRegistry.LUNAR_AIM_ARROW.get(),ctx.world());
            arrow.launch(ctx.damageOwner(),origin,direction.yRot((float)Math.toRadians(60-40*i)),spell.ironsNouveau$damage(ctx.level(),ctx.caster()),
                (float)(2.5+AugmentScaling.radius(ctx.stats().getAoeMultiplier())),target);
            NativeSpellDamage.bind(arrow,ctx.context());spawned|=EffectResources.spawnOnce(ctx,arrow,225);
        }
        return spawned;
    }
}
