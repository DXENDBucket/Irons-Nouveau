package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.*;
import net.minecraft.world.phys.Vec3;
import dev.ironsnouveau.compat.apprentice.FireProjectileState;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.magicspear.MagicSpearMissileEntity",remap=false)
public abstract class ApprenticeFireSpearMotion implements dev.ironsnouveau.compat.apprentice.FireSpearControl {
 @Invoker("startBoost") public abstract void ironsNouveau$boost();
 @ModifyVariable(method="moveWithImpactCheck",at=@At("HEAD"),argsOnly=true,remap=false)
 private Vec3 ironsNouveau$speed(Vec3 movement){var s=((FireProjectileState)this).ironsNouveau$session();return s==null?movement:movement.scale(s.plan().modifiers().speedMultiplier());}
}
