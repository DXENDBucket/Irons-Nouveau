package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.autoturret.AutoTurret",remap=false)
public interface ApprenticeAutoTurretAccess {
 @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
 @Invoker("getProjectileCount") int ironsNouveau$count(int level,LivingEntity caster);
 @Invoker("getTurretHealth") int ironsNouveau$health(int level);
}
