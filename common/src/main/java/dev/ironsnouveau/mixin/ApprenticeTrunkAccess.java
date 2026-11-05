package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.companiontrunk.CompanionTrunk",remap=false)
public interface ApprenticeTrunkAccess {@Invoker("getCompanionHealth") int ironsNouveau$health(int level,LivingEntity caster);}
