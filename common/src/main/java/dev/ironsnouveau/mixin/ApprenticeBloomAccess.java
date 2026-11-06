package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.healingbloom.HealingBloom",remap=false)
public interface ApprenticeBloomAccess {
 @Invoker("restorePlacement") java.util.Optional<?> ironsNouveau$restore(net.minecraft.world.level.Level world,io.redspace.ironsspellbooks.api.magic.MagicData data);
 @Invoker("getBloomHealth") int ironsNouveau$health(int level,LivingEntity caster);
 @Invoker("getRange") int ironsNouveau$range(int level,LivingEntity caster);
 @Invoker("getMatureIntervalTick") int ironsNouveau$fruit(int level,LivingEntity caster);
}
