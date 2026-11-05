package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.CelestialOrigin;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets={"jp.aquafactory.apprenticecodex.spell.illuminatestellar.IlluminateStellarStarEntity","jp.aquafactory.apprenticecodex.spell.uniteluna.UniteLunaMoonEntity"},remap=false)
public abstract class ApprenticeCelestialTickMixin {
    @WrapMethod(method="tickServer",remap=false)
    private void ironsNouveau$tick(Operation<Void> original){CelestialOrigin.run((Entity)(Object)this,()->original.call());}
    @WrapMethod(method="onAntiMagic",remap=false)
    private void ironsNouveau$counter(MagicData data,Operation<Void> original){CelestialOrigin.run((Entity)(Object)this,()->original.call(data));}
}
