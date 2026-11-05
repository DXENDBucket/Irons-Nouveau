package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.breachingenemy.BreachingEnemy",remap=false)
public interface ApprenticeBreachingEnemyAccess { @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster); }
