package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.CelestialOrigin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
/** Keep native swept hitbox, wall tests, shrinking render and victim tracking. */
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.fujin.FujinSlashProjectileEntity",remap=false)
public abstract class ApprenticeFujinProjectileMixin {
 @WrapMethod(method={"tick","m_8119_"},remap=false)
 private void ironsNouveau$tick(Operation<Void> original){
  var entity=(Entity)(Object)this;if(entity.level().isClientSide){original.call();return;}
  CelestialOrigin.run(entity,original::call);
 }
}
