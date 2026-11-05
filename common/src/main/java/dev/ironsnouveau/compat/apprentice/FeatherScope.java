package dev.ironsnouveau.compat.apprentice;
import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.ironsnouveau.bridge.Resolution;
public record FeatherScope(Resolution ctx,ExecutionAnchor anchor){
 private static final ThreadLocal<FeatherScope> CURRENT=new ThreadLocal<>();
 public static FeatherScope current(){return CURRENT.get();}
 public void run(Runnable action){var previous=CURRENT.get();CURRENT.set(this);try{action.run();}finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}}
}
