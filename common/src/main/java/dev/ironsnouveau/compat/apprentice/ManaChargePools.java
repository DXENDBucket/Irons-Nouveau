package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.TriggerMana;
import dev.arsconflux.api.resource.*;
import net.minecraft.world.entity.LivingEntity;
/** Recover only a known physical pool. Unknown custom accounts are never silently credited elsewhere. */
public final class ManaChargePools {
 public enum Kind { ARS,IRON,UNSUPPORTED }
 public static Kind kind(Resolution ctx,LivingEntity recipient){
  var account=recipient==ctx.caster()?TriggerMana.of(ctx.context()).account():TriggerMana.of(null,recipient).account();
  if(!(account.reservationKey() instanceof ResourcePoolKey key)||key.owner()!=recipient)return Kind.UNSUPPORTED;
  if(key.kind().equals("ars_nouveau:mana"))return ArsManaPools.of(recipient)!=null?Kind.ARS:Kind.UNSUPPORTED;
  if(key.kind().equals("irons_spellbooks:mana"))return Kind.IRON;
  return Kind.UNSUPPORTED;
 }
 private ManaChargePools(){}
}
