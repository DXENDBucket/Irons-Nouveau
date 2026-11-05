package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeInscribeIceAccess;
import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.arsconflux.api.damage.SpellPower;
import dev.arsconflux.api.school.SchoolDamage;
import jp.aquafactory.apprenticecodex.spell.inscribeice.*;
import net.minecraft.world.phys.*;
import net.minecraft.server.level.ServerLevel;
/** Keep the native fan, jitter, release buckets and notch/burst payload. */
public final class InscribeIceAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx,HitResult hit){
        var anchor=ExecutionAnchor.beneficial(ctx.withTarget(hit).context(),ExecutionAnchor.Basis.EYES,Vec3.ZERO);
        if(anchor==null||!anchor.valid(ctx.world(),ctx.context()))return false;
        var pose=anchor.sample();var forward=pose.direction();var right=new Vec3(0,1,0).cross(forward);
        if(right.lengthSqr()<1e-8)right=new Vec3(1,0,0);else right=right.normalize();
        var origin=anchor.entity()==null?pose.origin():pose.origin().add(forward.scale(.4)).add(0,-.25,0);
        var spell=(InscribeIce)ctx.spell();var weights=SchoolDamage.current();
        var job=new InscribeIceDaggerThrowJob(ctx.world(),ctx.damageOwner(),spell.getProjectileCount(ctx.level(),ctx.caster()),
            ((ApprenticeInscribeIceAccess)spell).ironsNouveau$damage(ctx.level(),ctx.caster()),spell.getBurstDamage(ctx.level(),ctx.caster()),origin,forward,right){
            @Override public void tick(ServerLevel world){
                SpellPower.during(ctx.context(),weights,()->EffectResources.paidChildren(ctx,110,()->{super.tick(world);return true;}));
            }
        };
        job.tick(ctx.world());InscribeIceDaggerThrowJobManager.submit(ctx.world(),job);return true;
    }
}
