package dev.ironsnouveau.mixin;
import dev.arsconflux.api.damage.NativeSpellDamage;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.anchorblink.AnchorBlinkDaggerEntity",remap=false)
public abstract class ApprenticeAnchorDamageMixin {
    // Custom utility call stays unmapped; the overridden Minecraft caller uses its production name too.
    @ModifyArg(method={"onHitEntity","m_5790_"},at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;getDamageSource(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/damagesource/DamageSource;",remap=false),index=2,remap=false)
    private Entity ironsNouveau$damageOwner(Entity actor){
        var frame=NativeSpellDamage.context((Entity)(Object)this);
        return frame!=null && frame.damageOwner()!=null?frame.damageOwner():actor;
    }
}
