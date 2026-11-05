package dev.ironsnouveau.compat.apprentice;
/** Changes only native item lifetime while a bridge grant runs; native recast/events own cleanup. */
public final class BoundWeaponScope {
 private static final ThreadLocal<Double> DURATION=new ThreadLocal<>();
 public static int duration(int nativeTicks){var scale=DURATION.get();return scale==null?nativeTicks:dev.ironsnouveau.casting.EffectResources.ticks(nativeTicks*scale);}
 public static void run(double duration,Runnable grant){var old=DURATION.get();DURATION.set(duration);try{grant.run();}finally{if(old==null)DURATION.remove();else DURATION.set(old);}}
 private BoundWeaponScope(){}
}
