package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.NaturePayload;
import dev.arsconflux.api.damage.NativeSpellDamage;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.healingbloom.HealingBloomEntity",remap=false)
public abstract class ApprenticeBloomPayloadMixin {
 @WrapMethod(method="damageUndead",remap=false)
 private void ironsNouveau$native(ServerLevel world,Operation<Void> original){NaturePayload.run((Entity)(Object)this,()->original.call(world));}
 @ModifyArg(method="damageUndead",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;getDamageSource(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/damagesource/DamageSource;",remap=false),index=2,remap=false)
 private Entity ironsNouveau$owner(Entity original){var frame=NativeSpellDamage.context((Entity)(Object)this);return frame==null?original:frame.damageOwner();}
}
