package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.TriggerMana;
import dev.ironsnouveau.mixin.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.spell.linearbuild.LinearBuild;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
public final class LinearBuildAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  if(!(ctx.caster() instanceof ServerPlayer player))return false;
  var access=(ApprenticeLinearAccess)ctx.spell();var data=new MagicData();
  if(hit instanceof BlockHitResult block&&hit.getType()==HitResult.Type.BLOCK){
   if(!ctx.world().hasChunkAt(block.getBlockPos())||!access.ironsNouveau$range(player,block.getBlockPos()))return false;
   var target=new LinearBuild.LinearBuildCastData();((ApprenticeLinearDataAccess)target).ironsNouveau$position(block.getBlockPos());((ApprenticeLinearDataAccess)target).ironsNouveau$face(block.getDirection());data.setAdditionalCastData(target);
  }else if(!(hit instanceof EntityHitResult e)||e.getEntity()!=player||!ctx.spell().checkPreCastConditions(ctx.world(),ctx.level(),player,data))return false;
  var scope=new LinearBuildScope(player,TriggerMana.of(ctx.context()),access.ironsNouveau$cost(player));
  try{scope.run(()->ctx.spell().onCast(ctx.world(),ctx.level(),player,CastSource.NONE,data));}
  finally{data.setAdditionalCastData(null);}
  if(scope.empty)player.displayClientMessage(net.minecraft.network.chat.Component.translatable("ui.apprenticecodex.linear_build.deplete_mana").withStyle(net.minecraft.ChatFormatting.RED),true);
  return scope.placed>0;
 }
}
