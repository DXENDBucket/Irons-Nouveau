package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.artisansmash.ArtisanSmash",remap=false)
public interface ApprenticeFireSmashAccess { @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
@Invoker("getSplashRadius") float ironsNouveau$radius(int level,LivingEntity caster); }
