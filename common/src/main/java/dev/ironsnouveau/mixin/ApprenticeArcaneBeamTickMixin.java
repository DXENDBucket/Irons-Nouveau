package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.CelestialOrigin;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.arcanebeam.ArcaneBeamEntity",remap=false)
public abstract class ApprenticeArcaneBeamTickMixin {
 @WrapMethod(method={"tick","m_8119_"},remap=false)
 private void ironsNouveau$tick(Operation<Void> original){Entity beam=(Entity)(Object)this;if(beam.level().isClientSide){original.call();return;}CelestialOrigin.run(beam,()->original.call());}
}
