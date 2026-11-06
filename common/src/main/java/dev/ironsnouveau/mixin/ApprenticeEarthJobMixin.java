package dev.ironsnouveau.mixin;

import dev.ironsnouveau.compat.apprentice.EarthForgeWork;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.earthforge.EarthForgeJob", remap=false)
public abstract class ApprenticeEarthJobMixin implements EarthForgeWork {
    @Shadow @Final private ServerPlayer placingPlayer;
    @Shadow @Final private net.minecraft.core.Direction effectDirection;
    @Shadow private boolean complete;
    @Unique private boolean ironsNouveau$managed;
    public void ironsNouveau$managed() { ironsNouveau$managed = true; }

    @Inject(method="tick", at=@At("HEAD"), cancellable=true)
    private void ironsNouveau$owner(ServerLevel world, CallbackInfo ci) {
        if (ironsNouveau$managed && (placingPlayer == null || placingPlayer.isRemoved() || !placingPlayer.isAlive() || placingPlayer.level() != world)) {
            complete = true;
            ci.cancel();
        }
    }

    @Inject(method="tryPlace", at=@At("HEAD"), cancellable=true)
    private void ironsNouveau$loaded(ServerLevel world, BlockPos pos, CallbackInfo ci) {
        if (ironsNouveau$managed && (!world.hasChunkAt(pos) || world.isOutsideBuildHeight(pos)
                || !world.getWorldBorder().isWithinBounds(pos) || !world.mayInteract(placingPlayer, pos)
                || !placingPlayer.mayUseItemAt(pos, effectDirection, placingPlayer.getMainHandItem()))) ci.cancel();
    }
}
