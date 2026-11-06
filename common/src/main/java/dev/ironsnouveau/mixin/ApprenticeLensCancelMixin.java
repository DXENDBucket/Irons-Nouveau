package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.LensScope;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.otherworldlens.OtherworldLens",remap=false)
public abstract class ApprenticeLensCancelMixin {
    @WrapOperation(method="onServerCastTick",at=@At(value="INVOKE",target="Lio/redspace/ironsspellbooks/api/util/Utils;serverSideCancelCast(Lnet/minecraft/server/level/ServerPlayer;)V",remap=false),remap=false)
    private void ironsNouveau$cancel(ServerPlayer viewer,Operation<Void> original) {
        var frame=LensScope.current();
        if(frame!=null&&frame.actor()==viewer){frame.cancel();return;}
        original.call(viewer);
    }
}
