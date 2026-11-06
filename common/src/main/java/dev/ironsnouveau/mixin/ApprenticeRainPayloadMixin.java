package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.NaturePayload;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import org.spongepowered.asm.mixin.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.gracedrain.GracedRainCloudEntity",remap=false)
public abstract class ApprenticeRainPayloadMixin {
 @WrapMethod(method="tickOnServer",remap=false)
 private void ironsNouveau$native(ServerLevel world,Operation<Void> original){NaturePayload.run((Entity)(Object)this,()->original.call(world));}
}
