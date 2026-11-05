package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeCelestialAccess;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.illuminatestellar.IlluminateStellarStarEntity;
import jp.aquafactory.apprenticecodex.spell.uniteluna.UniteLunaMoonEntity;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** Complete native payloads. Ars selects the emitter; native entities own all later phases. */
public final class CelestialAdapter implements LocationSpellAdapter {
    private final boolean moon;
    public CelestialAdapter(boolean moon) { this.moon=moon; }
    public boolean applyAt(Resolution ctx,HitResult hit) {
        var anchor=ApprenticeAnchors.beneficial(ctx,hit);
        if(anchor==null)return false;
        var pose=anchor.sample();var frame=ctx.withTarget(hit).withExecutor(anchor.entity());
        float damage=((ApprenticeCelestialAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());
        if(moon) {
            var entity=new UniteLunaMoonEntity(EntityRegistry.UNITE_LUNA_MOON.get(),ctx.world(),ctx.damageOwner());
            var base=pose.origin().add(0,anchor.entity()==null?0:-.5,0);var position=base;
            for(double distance:new double[]{.9,.7,.48,.24,0}) {
                var candidate=base.add(pose.direction().scale(distance));
                if(!ctx.world().getBlockCollisions(null,new AABB(candidate,candidate).inflate(.75)).iterator().hasNext()) {position=candidate;break;}
            }
            entity.setPos(position);entity.setDamage(damage);entity.shoot(pose.direction());entity.setOldPosAndRot();
            CelestialOrigin.bind(entity,frame,anchor);
            return EffectResources.spawnOnce(frame,entity,160);
        }
        Entity fallback=findTarget(ctx,pose.origin(),pose.direction());
        int count=ctx.world().random.nextInt(2)+3;boolean spawned=false;
        float yaw=(float)Math.toDegrees(Math.atan2(-pose.direction().x,pose.direction().z));
        float pitch=(float)-Math.toDegrees(Math.atan2(pose.direction().y,pose.direction().horizontalDistance()));
        for(int i=0;i<count;i++) {
            var random=ctx.world().random;
            float spread=-60+120f*i/(count-1)+(random.nextFloat()*2-1)*10;
            var direction=Vec3.directionFromRotation(pitch+(random.nextFloat()*2-1)*10,yaw+spread);
            var star=new IlluminateStellarStarEntity(EntityRegistry.ILLUMINATE_STELLAR_STAR.get(),ctx.world(),ctx.damageOwner());
            var base=pose.origin().add(0,anchor.entity()==null?0:-.4,0);var position=base;
            for(double distance:new double[]{.55,.35,.18,0}) {
                var candidate=base.add(direction.scale(distance));
                if(ctx.world().noCollision(star,star.makeSpawnCheckAabb(candidate))) {position=candidate;break;}
            }
            star.setPos(position);star.setDamage(damage);star.setDriftProfile(direction);star.setFallbackTarget(fallback);star.setOldPosAndRot();
            CelestialOrigin.bind(star,frame,anchor);
            spawned|=EffectResources.spawnOnce(frame,star,105);
        }
        return spawned;
    }
    private static Entity findTarget(Resolution ctx,Vec3 origin,Vec3 direction) {
        var block=ctx.world().clip(new ClipContext(origin,origin.add(direction.scale(64)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,ctx.caster()));
        var result=ProjectileUtil.getEntityHitResult(ctx.world(),ctx.caster(),origin,block.getLocation(),new AABB(origin,block.getLocation()).inflate(2),
                e->e.isPickable()&&CombatTools.isValidCombatTarget(e,ctx.damageOwner())&&!dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),e));
        return result==null?null:CombatTools.resolutePartEntity(result.getEntity());
    }
}
