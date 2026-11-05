package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.anchorblink.AnchorBlink",remap=false)
public interface ApprenticeAnchorAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
    @Invoker("getSpeed") float ironsNouveau$speed();
    @Invoker("getAnchorEstablishmentRange") float ironsNouveau$range(int level,LivingEntity caster);
}
