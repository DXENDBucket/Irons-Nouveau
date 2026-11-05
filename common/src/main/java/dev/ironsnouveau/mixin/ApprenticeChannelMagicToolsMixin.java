package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.utility.MagicTools",remap=false)
public abstract class ApprenticeChannelMagicToolsMixin {
 @WrapMethod(method="cancelCasting",remap=false)
 private static void ironsNouveau$cancel(LivingEntity actor,boolean trigger,Operation<Void> original){var f=ApprenticeChannelScope.current();if(f!=null&&f.repair()&&f.actor()==actor){f.cancel();return;}original.call(actor,trigger);}
 @WrapMethod(method="recoverManaSafely",remap=false)
 private static void ironsNouveau$restore(LivingEntity actor,MagicData data,float amount,Operation<Void> original){
  var f=ApprenticeChannelScope.current();if(f==null||!f.charge()||f.actor()!=actor||f.data()!=data){original.call(actor,data,amount);return;}
  if(f.restorePool()==ManaChargePools.Kind.ARS)dev.arsconflux.api.resource.ArsManaPools.restore(actor,Math.max(0,amount));
  else if(f.restorePool()==ManaChargePools.Kind.IRON){original.call(actor,MagicData.getPlayerMagicData(actor),amount);if(actor instanceof net.minecraft.server.level.ServerPlayer player)dev.ironsnouveau.platform.IronManaSync.send(player,MagicData.getPlayerMagicData(actor));}
 }
}
