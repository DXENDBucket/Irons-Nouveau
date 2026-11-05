package dev.ironsnouveau.mixin;

import io.redspace.ironsspellbooks.api.magic.MagicData;
import jp.aquafactory.apprenticecodex.spell.higanbana.HiganbanaKatanaEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.higanbana.Higanbana", remap=false)
public interface ApprenticeHiganbanaAccess {
    @Invoker("onInitialCastWithWeapon")
    void ironsNouveau$initialize(Level world, int level, LivingEntity caster, MagicData data, HiganbanaKatanaEntity weapon);
}
