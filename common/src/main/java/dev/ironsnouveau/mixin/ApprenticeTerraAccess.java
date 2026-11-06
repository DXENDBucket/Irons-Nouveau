package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.terraresonance.TerraResonance",remap=false)
public interface ApprenticeTerraAccess {
 @Invoker("getRange") int ironsNouveau$range(int level,Entity caster);
}
