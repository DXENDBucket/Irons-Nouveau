package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.HarvestMoonScope;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.spell.harvestmoon.HarvestMoonJob;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.harvestmoon.HarvestMoon", remap=false)
public abstract class ApprenticeHarvestMixin {
    @ModifyReturnValue(method="getRange", at=@At("RETURN"))
    private double ironsNouveau$area(double original) {
        var scope = HarvestMoonScope.current();
        return scope == null ? original : original + scope.extraRange;
    }

    @WrapOperation(method="onCast", at=@At(value="INVOKE", target="Ljp/aquafactory/apprenticecodex/spell/harvestmoon/HarvestMoonJobManager;submit(Lnet/minecraft/server/level/ServerLevel;Ljp/aquafactory/apprenticecodex/spell/harvestmoon/HarvestMoonJob;)V"))
    private void ironsNouveau$submitted(ServerLevel world, HarvestMoonJob job, Operation<Void> original) {
        original.call(world, job);
        var scope = HarvestMoonScope.current();
        if (scope != null) scope.submitted = true;
    }

    // BridgeGlyph plays the finish sound after a successful activation; avoid a duplicate or empty-field sound.
    @WrapOperation(method="onCast", at=@At(value="INVOKE", target="Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onCast(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V"))
    private void ironsNouveau$sound(jp.aquafactory.apprenticecodex.spell.harvestmoon.HarvestMoon spell, Level world, int level, LivingEntity caster, CastSource source, MagicData data, Operation<Void> original) {
        if (HarvestMoonScope.current() == null) original.call(spell, world, level, caster, source, data);
    }
}
