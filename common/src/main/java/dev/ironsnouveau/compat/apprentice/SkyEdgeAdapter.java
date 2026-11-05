package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeSkyEdgeAccess;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.skyedge.SkyEdgeProjectileEntity;
import jp.aquafactory.apprenticecodex.utility.*;
import net.minecraft.world.phys.*;

/** Full native delayed volley, with origin and aim supplied by an execution anchor. */
public final class SkyEdgeAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null) return false;
        var pose = anchor.sample();var random = ctx.world().random;
        var forward = pose.direction();var right = forward.cross(new Vec3(0,1,0));
        if (right.lengthSqr() < 1e-8) right = new Vec3(1,0,0);else right = right.normalize();
        var up = right.cross(forward).normalize();
        var block = ctx.world().clip(new net.minecraft.world.level.ClipContext(pose.origin(), pose.origin().add(forward.scale(64)),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, ctx.caster()));
        Vec3 target = block.getLocation();
        if (anchor.entity() != null) target = RaycastTools.raycast(anchor.entity(), forward, 64, 1,
                e -> CombatTools.isValidCombatTarget(e, ctx.damageOwner()) && !dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(), e)).hitPosition();
        var access = (ApprenticeSkyEdgeAccess)ctx.spell();boolean spawned = false;
        for (int i = 0; i < access.ironsNouveau$count(ctx.level(), ctx.caster()); i++) {
            var sword = new SkyEdgeProjectileEntity(EntityRegistry.SKY_EDGE_PROJECTILE.get(), ctx.world(), ctx.damageOwner());
            Vec3 origin = pose.origin();
            for (int attempt = 0; attempt < 8; attempt++) {
                double angle = Math.PI * (1 + (1.0/3 + random.nextDouble()*4.0/3));
                double radius = 1.25 + random.nextDouble()*.75;
                var candidate = pose.origin().subtract(forward.scale(.5 + random.nextDouble()*.5))
                        .add(up.scale(Math.cos(angle)*radius)).add(right.scale(Math.sin(angle)*radius));
                sword.setPos(candidate);
                if (ctx.world().noCollision(sword, sword.getBoundingBox().inflate(.05))) {origin = candidate;break;}
            }
            var endpoint = target.add((random.nextDouble()-.5)*.75, (random.nextDouble()-.5)*.75, (random.nextDouble()-.5)*.75);
            sword.setPos(origin);sword.setDamage(access.ironsNouveau$damage(ctx.level(), ctx.caster()));
            sword.setProjectileVelocity(endpoint.subtract(origin).normalize(), 2.4 + random.nextDouble()*.1);
            sword.setStandbyTicks(10 + Math.round(random.nextFloat()*5));
            spawned |= EffectResources.spawnOnce(ctx, sword, 105);
        }
        return spawned;
    }
}
