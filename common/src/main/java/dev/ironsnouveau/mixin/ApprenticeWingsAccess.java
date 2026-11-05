package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.demicreatorwings.DemicreatorWings",remap=false)
public interface ApprenticeWingsAccess {
    @Invoker("getActivateArea") int ironsNouveau$radius(int level, LivingEntity caster);
    @Invoker("getDuration") int ironsNouveau$duration(int level, LivingEntity caster);
}
