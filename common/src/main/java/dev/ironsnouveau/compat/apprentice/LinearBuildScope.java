package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.casting.TriggerMana;
/** One native placement invocation, with the selected bridge account and success tracking. */
public final class LinearBuildScope {
 private static final ThreadLocal<LinearBuildScope> CURRENT=new ThreadLocal<>();
 public final net.minecraft.server.level.ServerPlayer player;public final TriggerMana mana;public final int perBlock;public int placed;public boolean empty;
 public LinearBuildScope(net.minecraft.server.level.ServerPlayer player,TriggerMana mana,int perBlock){this.player=player;this.mana=mana;this.perBlock=Math.max(0,perBlock);}
 public static LinearBuildScope current(){return CURRENT.get();}
 public void run(Runnable action){var old=CURRENT.get();CURRENT.set(this);try{action.run();}finally{if(old==null)CURRENT.remove();else CURRENT.set(old);}}
}
