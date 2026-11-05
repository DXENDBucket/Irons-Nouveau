package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.arcanebeam.ArcaneBeam",remap=false)
public interface ApprenticeArcaneBeamAccess {
 @Invoker("getDamage") float ironsNouveau$damage(int rank,LivingEntity caster);
 @Invoker("getChargeDamageAmplifier") int ironsNouveau$charge(int rank,LivingEntity caster);
}
