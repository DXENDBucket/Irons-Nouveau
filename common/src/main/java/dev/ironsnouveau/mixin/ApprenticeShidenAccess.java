package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.shiden.Shiden",remap=false)
public interface ApprenticeShidenAccess { @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
@Invoker("getBlockPenetrationDamageMultiplier") float ironsNouveau$penetration(int level); }
