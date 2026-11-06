package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import java.util.Optional;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.grindrunner.GrindRunner",remap=false)
public interface ApprenticeWheelAccess {
    @Invoker("getDamage") float ironsNouveau$damage(int level,LivingEntity caster);
    @Invoker("getGrindItemPerSecond") float ironsNouveau$processing(int level,LivingEntity caster);
    @Invoker("getLaunchSpeed") double ironsNouveau$launch(int level,LivingEntity caster);
    @Invoker("findSummonGroundPosition") Optional<Vec3> ironsNouveau$ground(Level world,LivingEntity caster);
}
