package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.arsconflux.api.damage.NativeSpellDamage;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.damagesource.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.phalanxcharge.PhalanxChargeBeamEntity",remap=false)
public abstract class ApprenticePhalanxBeamMixin {
    // Keep the native geometric owner so a downward thrust cannot hit its own allied executor.
    @WrapOperation(method="damageHitTargets",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;getDamageSource(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/damagesource/DamageSource;"),remap=false)
    private DamageSource ironsNouveau$credit(Level world,Entity direct,Entity actor,ResourceKey<DamageType> type,Operation<DamageSource> original) {
        var frame=NativeSpellDamage.context((Entity)(Object)this);
        return original.call(world,direct,frame==null?actor:frame.damageOwner(),type);
    }
}
