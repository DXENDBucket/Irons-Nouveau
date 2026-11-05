package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tirovolley.TiroVolley$TiroVolleyCastData",remap=false)
public interface ApprenticeTiroDataAccess {@Accessor("startGameTick") void ironsNouveau$start(long tick);}
