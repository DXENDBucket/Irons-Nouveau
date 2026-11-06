package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.otherworldlens.OtherworldLensClientController",remap=false)
public abstract class ApprenticeLensClientMixin {
    @WrapMethod(method="isCastingOtherworldLens",remap=false)
    private static boolean ironsNouveau$lease(Player player,Operation<Boolean> original) {
        return original.call(player)||dev.ironsnouveau.client.LensClientState.active(player);
    }
}
