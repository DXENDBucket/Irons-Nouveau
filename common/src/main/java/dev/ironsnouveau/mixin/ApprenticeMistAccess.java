package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.mistform.MistForm", remap=false)
public interface ApprenticeMistAccess {
    @Invoker("getDuration") int ironsNouveau$duration(int level, LivingEntity caster);
}
