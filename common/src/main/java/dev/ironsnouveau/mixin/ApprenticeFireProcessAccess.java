package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.thermalprocess.ThermalProcess",remap=false)
public interface ApprenticeFireProcessAccess { @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
@Invoker("getBurnItemPerSecond") float ironsNouveau$processing(int level,LivingEntity caster); }
