package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import dev.arsconflux.api.execution.ExecutionAnchor;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
/** Geometry only: ownership, damage and spell power continue to belong to the original caster. */
public record TiroScope(Vec3 origin,Vec3 direction,Resolution context,ExecutionAnchor anchor) {
 private static final ThreadLocal<TiroScope> CURRENT=new ThreadLocal<>();
 public static TiroScope current(){return CURRENT.get();}
 public static TiroScope of(Resolution ctx,ExecutionAnchor anchor){var p=anchor.sample();return new TiroScope(p.origin(),p.direction(),ctx,anchor);}
 public static TiroScope of(Entity entity){return new TiroScope(CelestialOrigin.pose(entity,false,entity.position()),CelestialOrigin.pose(entity,true,entity.getLookAngle()),null,null);}
 public void run(Runnable action){var old=CURRENT.get();CURRENT.set(this);try{action.run();}finally{if(old==null)CURRENT.remove();else CURRENT.set(old);}}
 public static boolean allowed(Entity target){var s=current();return s==null||s.context==null||target!=s.anchor.entity()&&!dev.arsconflux.api.targeting.Allies.areAllies(s.context.caster(),target);}
 public Vec3 offset(double back,double side,double up){
  var flat=new Vec3(direction.x,0,direction.z);if(flat.lengthSqr()<1e-8)flat=new Vec3(0,0,1);else flat=flat.normalize();
  return origin.add(flat.scale(-back)).add(new Vec3(-flat.z,0,flat.x).scale(side)).add(0,up,0);
 }
}
