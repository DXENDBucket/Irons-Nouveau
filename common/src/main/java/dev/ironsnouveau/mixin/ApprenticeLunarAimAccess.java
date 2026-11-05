package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.lunaraim.LunarAim",remap=false)
public interface ApprenticeLunarAimAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level, LivingEntity caster);
}
