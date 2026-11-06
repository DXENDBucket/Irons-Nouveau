package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.otherworldlens.OtherworldLens$OtherworldLensCastData",remap=false)
public interface ApprenticeLensDataAccess {
    @Accessor("sessionId") java.util.UUID ironsNouveau$sessionId();
}
