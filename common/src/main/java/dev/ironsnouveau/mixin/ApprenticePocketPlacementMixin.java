package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.TamersPocketAdapter;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.server.level.*;
import net.minecraft.core.BlockPos;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tamerspocket.TamersPocket",remap=false)
public abstract class ApprenticePocketPlacementMixin {
 @WrapOperation(method="findDeployPositions",at=@At(value="INVOKE",target="Lnet/minecraft/server/level/ServerPlayer;blockPosition()Lnet/minecraft/core/BlockPos;",remap=true),remap=false)
 private BlockPos ironsNouveau$origin(ServerPlayer player,Operation<BlockPos> original){var p=TamersPocketAdapter.deployment();return p==null?original.call(player):BlockPos.containing(p);}
 @Inject(method="isSafeDeployPosition",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$loaded(ServerLevel world,ServerPlayer player,BlockPos pos,CallbackInfoReturnable<Boolean> cir){
  if(TamersPocketAdapter.deployment()!=null&&(!world.hasChunksAt(pos.offset(-1,-1,-1),pos.offset(1,2,1))||world.isOutsideBuildHeight(pos)||!world.getWorldBorder().isWithinBounds(pos)||!world.mayInteract(player,pos)))cir.setReturnValue(false);
 }
}
