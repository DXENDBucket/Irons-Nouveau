package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.frostrune.FrostRuneTrapBlockEntity",remap=false)
public abstract class ApprenticeFrostRuneBurstMixin {
    @WrapMethod(method="detonate") private void ironsNouveau$burst(boolean keep,Operation<Void> original){
        dev.ironsnouveau.compat.apprentice.FrostRunePower.detonate((jp.aquafactory.apprenticecodex.spell.frostrune.FrostRuneTrapBlockEntity)(Object)this,()->original.call(keep));
    }
}
