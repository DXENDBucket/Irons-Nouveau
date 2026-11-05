package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.phys.Vec3;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.combustionjet.CombustionJetWaveEntity",remap=false)
public interface ApprenticeFireWaveAccess { @Invoker("moveToCollisionLimitedSpawnPosition") void ironsNouveau$spawn(Vec3 direction); }
