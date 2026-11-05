package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.combustionjet.CombustionJet",remap=false)
public interface ApprenticeFireJetAccess { @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
@Invoker("getBurnDuration") int ironsNouveau$burn(int level); }
