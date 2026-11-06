package dev.ironsnouveau.mixin;
import jp.aquafactory.apprenticecodex.utility.BlockTargetData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.otherworldlens.OtherworldLensTargetSafety",remap=false)
public interface ApprenticeLensSafetyAccess {
    @Invoker("validate") static java.util.Optional<?> ironsNouveau$validate(Level world, LivingEntity viewer, BlockTargetData target, double range) { throw new AssertionError(); }
}
