package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.skyedge.SkyEdge",remap=false)
public interface ApprenticeSkyEdgeAccess { @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
@Invoker("getProjectileCount") int ironsNouveau$count(int level,LivingEntity caster); }
