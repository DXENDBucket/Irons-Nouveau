package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.arsconflux.api.damage.NativeSpellDamage;
import dev.arsconflux.api.context.CastContext;
import dev.arsconflux.api.targeting.Allies;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;

/** Persistent emitter pose, independent of ownership. Scope only exists during opted-in native calls. */
public final class CelestialOrigin {
    private static final String KEY="irons_nouveau_celestial";
    private static final ThreadLocal<Entity> CURRENT=new ThreadLocal<>();
    public static void bind(Entity entity,Resolution ctx,ExecutionAnchor anchor) {
        var tag=new CompoundTag();var pose=anchor.sample();
        if(anchor.entity()!=null)tag.putUUID("actor",anchor.entity().getUUID());
        tag.putUUID("caster",ctx.caster().getUUID());
        put(tag,"origin",pose.origin());put(tag,"direction",pose.direction());entity.getPersistentData().put(KEY,tag);
    }
    public static boolean managed(Entity entity){return entity.getPersistentData().contains(KEY);}
    public static Vec3 pose(Entity entity,boolean direction,Vec3 fallback) {
        if(!managed(entity))return fallback;
        var tag=entity.getPersistentData().getCompound(KEY);
        if(entity.level() instanceof ServerLevel world && tag.hasUUID("actor") && world.getEntity(tag.getUUID("actor")) instanceof LivingEntity actor && actor.isAlive())
            return direction?ExecutionAnchor.viewDirection(actor):actor.getEyePosition();
        return read(tag,direction?"direction":"origin");
    }
    public static void run(Entity entity,Runnable action) {
        if(!managed(entity)){action.run();return;}
        if(!(entity.level() instanceof ServerLevel world)||entity.isRemoved())return;
        var tag=entity.getPersistentData().getCompound(KEY);
        if(!(world.getEntity(tag.getUUID("caster")) instanceof LivingEntity caster)||!caster.isAlive()){entity.discard();return;}
        Entity old=CURRENT.get();CURRENT.set(entity);
        try {EffectResources.pulse(entity,()->{
            var frame=NativeSpellDamage.context(entity);
            if(frame==null)frame=CastContext.detached(caster,null,null);
            return NativeSpellDamage.during(frame,()->{action.run();return true;});
        });}finally{if(old==null)CURRENT.remove();else CURRENT.set(old);}
    }
    public static boolean allowed(Entity target) {
        var entity=CURRENT.get();if(entity==null||target==null)return true;
        var tag=entity.getPersistentData().getCompound(KEY);
        if(tag.hasUUID("actor")&&target.getUUID().equals(tag.getUUID("actor")))return false;
        if(entity.level() instanceof ServerLevel world && world.getEntity(tag.getUUID("caster")) instanceof LivingEntity caster)
            return !Allies.areAllies(caster,target);
        return false;
    }
    private static void put(CompoundTag tag,String key,Vec3 v){tag.putDouble(key+"X",v.x);tag.putDouble(key+"Y",v.y);tag.putDouble(key+"Z",v.z);}
    private static Vec3 read(CompoundTag tag,String key){return new Vec3(tag.getDouble(key+"X"),tag.getDouble(key+"Y"),tag.getDouble(key+"Z"));}
    private CelestialOrigin(){}
}
