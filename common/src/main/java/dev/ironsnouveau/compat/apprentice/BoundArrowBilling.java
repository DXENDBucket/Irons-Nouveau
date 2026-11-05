package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.casting.TriggerMana;
import dev.ironsnouveau.platform.ApprenticeBoundItems;
import dev.arsconflux.api.resource.ResourceCharge;
import jp.aquafactory.apprenticecodex.config.ApprenticeCodexServerConfig;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import java.util.function.Supplier;
/** Item use belongs to its wielder; the grant and the subsequent forged arrows are distinct actions. */
public final class BoundArrowBilling {
 public static final class Shot {final Player player;boolean paid=true;Shot(Player player){this.player=player;}}
 private static final ThreadLocal<Shot> CURRENT=new ThreadLocal<>();
 public static Shot current(){return CURRENT.get();}
 public static <T>T during(ItemStack stack,Player player,Supplier<T> action){
  var old=CURRENT.get();CURRENT.set(ApprenticeBoundItems.managed(stack)?new Shot(player):null);
  try{return action.get();}finally{if(old==null)CURRENT.remove();else CURRENT.set(old);}
 }
 private static int cost(){return (int)Math.ceil(Math.max(0,ApprenticeCodexServerConfig.boundBowForgeArrowManaCost()));}
 public static boolean canForge(Player player){return player.level().isClientSide||new ResourceCharge(TriggerMana.of(null,player).account(),cost()).affordableCount(1)>0;}
 public static void pay(Player player){var shot=CURRENT.get();if(shot!=null)shot.paid=TriggerMana.of(null,player).triggerAmount(cost(),()->true);}
 public static boolean maySpawn(){return CURRENT.get()==null||CURRENT.get().paid;}
 private BoundArrowBilling(){}
}
