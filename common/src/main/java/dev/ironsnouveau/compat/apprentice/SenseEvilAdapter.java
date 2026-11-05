package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.mixin.ApprenticeSenseEvilAccess;
import jp.aquafactory.apprenticecodex.network.Networks;
import jp.aquafactory.apprenticecodex.network.packet.SenseEvilHighlightsPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.*;
import java.util.*;
public final class SenseEvilAdapter implements LocationSpellAdapter {
 public static List<SenseEvilHighlightsPacket.TargetData> collect(Resolution ctx,ServerPlayer viewer,Vec3 center){
  double radius=((ApprenticeSenseEvilAccess)ctx.spell()).ironsNouveau$range(ctx.level(),ctx.caster())+viewer.getBbHeight()*.5+AugmentScaling.radius(ctx.stats().getAoeMultiplier());
  var box=new AABB(center,center).inflate(radius);var result=new ArrayList<SenseEvilHighlightsPacket.TargetData>();
  ApprenticeSenseEvilAccess.ironsNouveau$entities(ctx.world(),viewer,box,result);ApprenticeSenseEvilAccess.ironsNouveau$spawners(ctx.world(),box,result);return result;
 }
 public boolean applyAt(Resolution ctx,HitResult hit){
  ServerPlayer viewer;Vec3 center;
  if(hit instanceof EntityHitResult e){
   if(!(e.getEntity() instanceof ServerPlayer player)||!dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),player))return false;
   viewer=player;center=player.getBoundingBox().getCenter();
  }else if(hit instanceof BlockHitResult&&hit.getType()==HitResult.Type.BLOCK&&ctx.caster() instanceof ServerPlayer player){viewer=player;center=hit.getLocation();}else return false;
  var targets=collect(ctx,viewer,center);
  if(!targets.isEmpty())Networks.sendToPlayer(viewer,new SenseEvilHighlightsPacket(targets));
  return true; // A completed scan still costs mana when nothing was found, matching native behavior.
 }
}
