package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.servantgaze.ServantGaze",remap=false)
public interface ApprenticeServantAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
    @Invoker("getRadius") double ironsNouveau$radius();
}
