package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.ApprenticeChannelScope;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
/** Base native completion must not send a global finish animation for another live Iron cast. */
@Mixin(value=AbstractSpell.class,remap=false)
public abstract class ApprenticeChannelBaseMixin {
 @WrapMethod(method="onServerCastComplete",remap=false)
 private void ironsNouveau$complete(Level level,int rank,LivingEntity actor,MagicData data,boolean cancelled,Operation<Void> original){
  if(ApprenticeChannelScope.matches((AbstractSpell)(Object)this,actor,data)){data.resetCastingState();return;}original.call(level,rank,actor,data,cancelled);
 }
 @WrapMethod(method="onServerPreCast",remap=false)
 private void ironsNouveau$start(Level level,int rank,LivingEntity actor,MagicData data,Operation<Void> original){
  var f=ApprenticeChannelScope.current();
  if(f!=null&&f.ray()&&f.atPosition()&&ApprenticeChannelScope.matches((AbstractSpell)(Object)this,actor,data)){
   var p=f.resolution().context().target().getLocation();((AbstractSpell)(Object)this).getCastStartSound().ifPresent(sound->level.playSound(null,p.x,p.y,p.z,sound,net.minecraft.sounds.SoundSource.PLAYERS,.7f,1));return;
  }original.call(level,rank,actor,data);
 }
}
