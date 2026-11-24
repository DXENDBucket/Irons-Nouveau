package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.ArcaneBlastScope;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import jp.aquafactory.apprenticecodex.utility.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Group;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.arcaneblast.ArcaneBlast",remap=false)
public abstract class ApprenticeArcaneBlastMixin {
 @WrapOperation(method="onCast",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/RaycastTools;raycastFromEye(Lnet/minecraft/world/entity/Entity;DDLjava/util/function/Predicate;)Ljp/aquafactory/apprenticecodex/utility/RaycastTools$TargetResult;"),remap=false)
 private RaycastTools.TargetResult ironsNouveau$target(Entity actor,double range,double width,java.util.function.Predicate<Entity> filter,Operation<RaycastTools.TargetResult> original){var frame=ArcaneBlastScope.current();return frame==null?original.call(actor,range,width,filter):new RaycastTools.TargetResult(RaycastTools.TargetType.LIVING_ENTITY,frame.hit.getLocation(),frame.hit.getEntity(),null);}
 @Group(name="arcaneBlastDamage", min=1, max=1)
 @WrapOperation(method="onCast",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;applyDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;Lio/redspace/ironsspellbooks/api/spells/SchoolType;Ljp/aquafactory/apprenticecodex/utility/CombatTools$KnockbackTypes;)Z"),remap=false,require=0)
 private boolean ironsNouveau$legacyDamage(Entity target, float amount, DamageSource source,
         io.redspace.ironsspellbooks.api.spells.SchoolType school, CombatTools.KnockbackTypes knockback, Operation<Boolean> original) {
     return ironsNouveau$recordDamage(original.call(target, amount, source, school, knockback));
 }
 @Group(name="arcaneBlastDamage", min=1, max=1)
 @WrapOperation(method="onCast",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;applySpellDamage(Lnet/minecraft/world/entity/Entity;FLnet/minecraft/world/damagesource/DamageSource;Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;Ljp/aquafactory/apprenticecodex/utility/CombatTools$KnockbackTypes;)Z"),remap=false,require=0)
 private boolean ironsNouveau$spellDamage(Entity target, float amount, DamageSource source,
         AbstractSpell spell, CombatTools.KnockbackTypes knockback, Operation<Boolean> original) {
     return ironsNouveau$recordDamage(original.call(target, amount, source, spell, knockback));
 }
 @Unique
 private static boolean ironsNouveau$recordDamage(boolean success) {
     var frame = ArcaneBlastScope.current();
     if (frame != null) frame.damaged |= success;
     return success;
 }
 @WrapOperation(method="onCast",at=@At(value="INVOKE",target="Ljp/aquafactory/apprenticecodex/utility/CombatTools;getDamageSource(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/resources/ResourceKey;)Lnet/minecraft/world/damagesource/DamageSource;"),remap=false)
 private net.minecraft.world.damagesource.DamageSource ironsNouveau$owner(net.minecraft.world.level.Level world,Entity owner,net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> type,Operation<net.minecraft.world.damagesource.DamageSource> original){var frame=ArcaneBlastScope.current();return original.call(world,frame==null?owner:frame.owner,type);}
}
