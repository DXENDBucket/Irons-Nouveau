package dev.ironsnouveau.compat.apprentice;
import net.minecraft.world.phys.EntityHitResult;
public final class ArcaneBlastScope {
 public static final class Frame {public final EntityHitResult hit;public final net.minecraft.world.entity.LivingEntity owner;public boolean damaged;Frame(EntityHitResult hit,net.minecraft.world.entity.LivingEntity owner){this.hit=hit;this.owner=owner;}}
 private static final ThreadLocal<Frame> CURRENT=new ThreadLocal<>();
 public static Frame current(){return CURRENT.get();}
 public static boolean call(EntityHitResult hit,net.minecraft.world.entity.LivingEntity owner,Runnable action){var old=CURRENT.get();var frame=new Frame(hit,owner);CURRENT.set(frame);try{action.run();return frame.damaged;}finally{if(old==null)CURRENT.remove();else CURRENT.set(old);}}
 private ArcaneBlastScope(){}
}
