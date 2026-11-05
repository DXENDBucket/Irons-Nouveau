package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.core.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.linearbuild.LinearBuild$LinearBuildCastData",remap=false)
public interface ApprenticeLinearDataAccess {
 @Accessor("hitBlockPos") void ironsNouveau$position(BlockPos pos);
 @Accessor("hitFace") void ironsNouveau$face(Direction face);
}
