package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.otherworldlens.OtherworldLens",remap=false)
public interface ApprenticeLensAccess {
    @Invoker("getRange") static float ironsNouveau$range() { throw new AssertionError(); }
}
