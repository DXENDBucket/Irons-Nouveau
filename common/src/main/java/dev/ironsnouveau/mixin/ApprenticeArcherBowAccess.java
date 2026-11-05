package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.archermultiple.ArcherMultipleBowEntity",remap=false)
public interface ApprenticeArcherBowAccess {
 @Accessor("expirationGameTime") long ironsNouveau$expiry();
 @Accessor("expirationGameTime") void ironsNouveau$expiry(long value);
}
