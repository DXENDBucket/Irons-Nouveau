package dev.ironsnouveau.compat.apprentice;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.shapes.CollisionContext;
import org.joml.Vector3f;
import java.util.*;

/** Complements native player-only Mist Form movement/visual events for non-player recipients. */
public final class MistActors {
    private static final net.minecraft.resources.ResourceLocation EFFECT=dev.ironsnouveau.platform.Locations.id("apprenticecodex","mist_form");
    private static final Map<LivingEntity,Integer> SUBMERGED=new WeakHashMap<>();
    private static final DustParticleOptions MIST=new DustParticleOptions(new Vector3f(.88f,.98f,1),.85f);
    public static boolean active(Entity entity) {
        return entity instanceof LivingEntity living && !(living instanceof Player)
                && BuiltInRegistries.MOB_EFFECT.containsKey(EFFECT) && MistPlatform.active(living);
    }
    public static boolean canStand(LivingEntity actor) {
        if (!active(actor) || actor.isShiftKeyDown() || actor.isSpectator() || actor.isPassenger()) return false;
        var box=actor.getBoundingBox().deflate(.0001);
        var pos=new BlockPos.MutableBlockPos();
        for(int x=Mth.floor(box.minX);x<=Mth.floor(box.maxX);x++)
            for(int y=Mth.floor(box.minY);y<=Mth.floor(box.maxY);y++)
                for(int z=Mth.floor(box.minZ);z<=Mth.floor(box.maxZ);z++) {
                    pos.set(x,y,z);var fluid=actor.level().getFluidState(pos);
                    if(!fluid.isEmpty() && box.maxY>y && box.minY<y+fluid.getHeight(actor.level(),pos)) {
                        SUBMERGED.put(actor,actor.tickCount+20);return false;
                    }
                }
        var until=SUBMERGED.get(actor);
        if(until!=null && actor.tickCount<=until)return false;
        SUBMERGED.remove(actor);return true;
    }
    public static void tick(LivingEntity actor) {
        if(!active(actor)){SUBMERGED.remove(actor);return;}
        if(!actor.onGround() && !actor.isFallFlying() && !actor.isPassenger()) {
            var velocity=actor.getDeltaMovement();
            if(velocity.y<-.08)actor.setDeltaMovement(velocity.x,-.08,velocity.z);
            actor.fallDistance=0;
        }
        if(canStand(actor)) {
            var box=actor.getBoundingBox(); var pos=new BlockPos.MutableBlockPos();
            double surface=Double.NEGATIVE_INFINITY;
            for(int x=Mth.floor(box.minX+.05);x<=Mth.floor(box.maxX-.05);x++)
                for(int y=Mth.floor(box.minY-.18);y<=Mth.floor(box.minY+.08);y++)
                    for(int z=Mth.floor(box.minZ+.05);z<=Mth.floor(box.maxZ-.05);z++) {
                        pos.set(x,y,z);var block=actor.level().getBlockState(pos);
                        if(!block.getFluidState().isEmpty() && block.getCollisionShape(actor.level(),pos,CollisionContext.empty()).isEmpty())
                            surface=Math.max(surface,y+1.0);
                    }
            double target=surface+.02;
            if(Double.isFinite(target) && actor.getY()>=target-.35 && actor.getY()<=target+.65) {
                if(actor.getY()<target-.00001)actor.setPos(actor.getX(),target,actor.getZ());
                var velocity=actor.getDeltaMovement();
                if(velocity.y<0)actor.setDeltaMovement(velocity.x,0,velocity.z);
                actor.setOnGround(true);actor.fallDistance=0;
            }
        }
        if(actor.level() instanceof ServerLevel world && actor.tickCount%2==0) {
            var box=actor.getBoundingBox();var random=actor.getRandom();
            for(int i=0;i<2;i++)world.sendParticles(MIST,
                    Mth.lerp(random.nextDouble(),box.minX,box.maxX),
                    actor.getY()+.1+random.nextDouble()*Math.min(1.1,box.getYsize()*.65),
                    Mth.lerp(random.nextDouble(),box.minZ,box.maxZ),1,.08,.03,.08,.002);
        }
    }
    private MistActors() {}
}
