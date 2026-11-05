package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import java.util.function.BooleanSupplier;
/** Callback boundary contains no optional-native class, so base Iron hooks remain safe without Apprentice Codex. */
public final class ApprenticeChannelScope {
 public interface Frame {
  Resolution resolution();MagicData data();LivingEntity actor();Vec3 eyes();Vec3 direction();int elapsed();
  boolean repair();boolean charge();boolean ray();boolean atPosition();void cancel();ManaChargePools.Kind restorePool();
 }
 private static final ThreadLocal<Frame> CURRENT=new ThreadLocal<>();
 public static Frame current(){return CURRENT.get();}
 public static boolean call(Frame frame,BooleanSupplier action){var old=CURRENT.get();CURRENT.set(frame);try{return action.getAsBoolean();}finally{if(old==null)CURRENT.remove();else CURRENT.set(old);}}
 public static boolean matches(io.redspace.ironsspellbooks.api.spells.AbstractSpell spell,LivingEntity actor,MagicData data){var f=current();return f!=null&&f.resolution().spell()==spell&&f.actor()==actor&&f.data()==data;}
 private ApprenticeChannelScope(){}
}
