package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.AlchemyProjectileState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.compoundphial.CompoundPhialProjectileEntity",remap=false)
public abstract class ApprenticePhialImpactMixin {
    @WrapMethod(method={"onHitEntity","m_5790_"},remap=false)
    private void ironsNouveau$entity(EntityHitResult hit,Operation<Void> original) {
        var binding=((AlchemyProjectileState)this).ironsNouveau$alchemy();
        if(binding==null)original.call(hit);else binding.hit((Entity)(Object)this,hit,()->original.call(hit));
    }
    @WrapMethod(method={"onHitBlock","m_8060_"},remap=false)
    private void ironsNouveau$block(BlockHitResult hit,Operation<Void> original) {
        var binding=((AlchemyProjectileState)this).ironsNouveau$alchemy();
        if(binding==null)original.call(hit);else binding.hit((Entity)(Object)this,hit,()->original.call(hit));
    }
}
