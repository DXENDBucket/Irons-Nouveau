package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.ApprenticeTerraAccess;
import jp.aquafactory.apprenticecodex.spell.terraresonance.TerraResonanceJobManager;
import jp.aquafactory.apprenticecodex.utility.BlockTargetData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;
/** Native asynchronous search budgets, highlight packets and recipient validation remain intact. */
public final class TerraResonanceAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  if(!(ctx.caster() instanceof ServerPlayer player))return false;
  if(hit instanceof EntityHitResult e){
   if(e.getEntity()!=player)return false;
   var eye=player.getEyePosition();hit=ctx.world().clip(new ClipContext(eye,eye.add(player.getViewVector(1).scale(8)),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,player));
  }
  if(!(hit instanceof BlockHitResult block)||hit.getType()!=HitResult.Type.BLOCK)return false;
  var pos=block.getBlockPos();if(!ctx.world().hasChunkAt(pos)||ctx.world().isOutsideBuildHeight(pos)||!ctx.world().getWorldBorder().isWithinBounds(pos))return false;
  var data=new BlockTargetData();var face=block.getDirection();data.setTarget(pos,face,block.getLocation(),pos.relative(face),face.getOpposite());
  player.displayClientMessage(net.minecraft.network.chat.Component.translatable("ui.apprenticecodex.terra_resonance.prepare").withStyle(net.minecraft.ChatFormatting.GREEN),true);
  TerraResonanceJobManager.startPulsePair(ctx.world(),data);
  TerraResonanceJobManager.startSearch(ctx.world(),player,pos,face,((ApprenticeTerraAccess)ctx.spell()).ironsNouveau$range(ctx.level(),ctx.caster()));return true;
 }
}
