package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.edgedancer.EdgeDancer",remap=false)
public abstract class ApprenticeEdgeMixin {
 @WrapMethod(method="getDuration",remap=false)
 private int ironsNouveau$duration(int rank,LivingEntity actor,Operation<Integer> original){return BoundWeaponScope.duration(original.call(rank,actor));}
 @Inject(method="onCast",at=@At("HEAD"),remap=false)
 private void ironsNouveau$native(Level world,int rank,LivingEntity actor,CastSource source,MagicData data,CallbackInfo ci){actor.getPersistentData().remove(EquipmentCooldowns.KEY);}
}
