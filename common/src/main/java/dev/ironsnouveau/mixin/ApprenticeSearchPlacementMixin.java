package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.SearchBeaconAdapter;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.searchbeacon.SearchBeaconSummoning",remap=false)
public abstract class ApprenticeSearchPlacementMixin {
 @Inject(method="resolveSummonPosition",at=@At("HEAD"),cancellable=true,remap=false)
 private static void ironsNouveau$position(ServerLevel world,ServerPlayer owner,CallbackInfoReturnable<Vec3> cir){var p=SearchBeaconAdapter.placement();if(p!=null)cir.setReturnValue(p);}
}
