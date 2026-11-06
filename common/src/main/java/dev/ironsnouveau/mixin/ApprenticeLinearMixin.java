package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.LinearBuildScope;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.core.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import jp.aquafactory.apprenticecodex.spell.linearbuild.LinearBuildItemSource;
import java.util.Optional;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.linearbuild.LinearBuild",remap=false)
public abstract class ApprenticeLinearMixin {
 // The native loop reads each block before calling tryPlaceAt; trim before that read.
 @Inject(method="collectLinePositions",at=@At("RETURN"),cancellable=true,remap=false)
 private void ironsNouveau$loadedLine(CallbackInfoReturnable<java.util.List<BlockPos>> cir){
  var s=LinearBuildScope.current();if(s==null)return;
  var world=s.player.level();var loaded=new java.util.ArrayList<BlockPos>();
  for(var pos:cir.getReturnValue()){
   if(!world.hasChunkAt(pos)||world.isOutsideBuildHeight(pos)||!world.getWorldBorder().isWithinBounds(pos))break;
   loaded.add(pos);
  }
  cir.setReturnValue(loaded);
 }
 @WrapMethod(method="tryPlaceAt",remap=false)
 private boolean ironsNouveau$place(Level world,ServerPlayer player,ItemStack template,LinearBuildItemSource source,BlockPos pos,Direction face,Optional<BlockState> copy,Operation<Boolean> original){
  var s=LinearBuildScope.current();if(s==null)return original.call(world,player,template,source,pos,face,copy);
  if(!world.hasChunkAt(pos)||world.isOutsideBuildHeight(pos)||!world.getWorldBorder().isWithinBounds(pos)||!world.mayInteract(player,pos)||!player.mayUseItemAt(pos,face,template))return false;
  if(new dev.arsconflux.api.resource.ResourceCharge(s.mana.account(),s.perBlock).affordableCount(1)==0){s.empty=true;return false;}
  boolean placed=s.mana.triggerAmount(s.perBlock,()->original.call(world,player,template,source,pos,face,copy));if(placed)s.placed++;return placed;
 }
 @WrapOperation(method="onCast",at=@At(value="INVOKE",target="Lio/redspace/ironsspellbooks/api/spells/AbstractSpell;onCast(Lnet/minecraft/world/level/Level;ILnet/minecraft/world/entity/LivingEntity;Lio/redspace/ironsspellbooks/api/spells/CastSource;Lio/redspace/ironsspellbooks/api/magic/MagicData;)V",remap=false),remap=false)
 private void ironsNouveau$base(jp.aquafactory.apprenticecodex.spell.linearbuild.LinearBuild spell,Level world,int rank,LivingEntity actor,CastSource source,MagicData data,Operation<Void> original){if(LinearBuildScope.current()==null)original.call(spell,world,rank,actor,source,data);}
}
