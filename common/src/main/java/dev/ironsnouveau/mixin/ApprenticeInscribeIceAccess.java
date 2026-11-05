package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.inscribeice.InscribeIce",remap=false)
public interface ApprenticeInscribeIceAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level, LivingEntity caster);
}
