package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.ApprenticeChannelScope;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.manamending.ManaMending",remap=false)
public abstract class ApprenticeMendingCadenceMixin {
 @WrapMethod(method="shouldMendThisTick",remap=false)
 private boolean ironsNouveau$cadence(int rank,LivingEntity actor,MagicData data,Operation<Boolean> original){var f=ApprenticeChannelScope.current();return f!=null&&f.repair()&&f.data()==data&&f.actor()==actor?f.elapsed()>0&&f.elapsed()%10==0:original.call(rank,actor,data);}
}
