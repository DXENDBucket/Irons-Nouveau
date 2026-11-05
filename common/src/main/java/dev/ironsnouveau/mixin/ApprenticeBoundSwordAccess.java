package dev.ironsnouveau.mixin;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.boundsword.BoundSword",remap=false)
public interface ApprenticeBoundSwordAccess {@Invoker("getWeaponDamage") float ironsNouveau$damage(int level,LivingEntity caster);}
