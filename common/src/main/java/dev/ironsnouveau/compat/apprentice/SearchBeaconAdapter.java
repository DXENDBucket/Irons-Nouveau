package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import jp.aquafactory.apprenticecodex.spell.searchbeacon.*;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.*;
import net.minecraft.core.BlockPos;
/** Keep the native ownership, offerings, discovery records, refund and cancellation lifecycle. */
public final class SearchBeaconAdapter implements LocationSpellAdapter {
 private static final ThreadLocal<Vec3> PLACEMENT=new ThreadLocal<>();
 public static Vec3 placement(){return PLACEMENT.get();}
 public boolean applyAt(Resolution ctx,HitResult hit){
  if(!(ctx.caster() instanceof ServerPlayer owner))return false;
  Vec3 desired;
  if(hit instanceof BlockHitResult block&&hit.getType()==HitResult.Type.BLOCK){var f=block.getDirection();desired=hit.getLocation().add(f.getStepX()*.35,Math.max(0,f.getStepY())*.35+.05,f.getStepZ()*.35);}
  else if(hit instanceof EntityHitResult selected){var actor=selected.getEntity();desired=actor.getEyePosition().add(dev.arsconflux.api.execution.ExecutionAnchor.viewDirection(actor).scale(4.5));}
  else desired=hit.getLocation();
  Vec3 position=null;
  for(int i=0;i<5;i++){
   var p=desired.add(0,i*.25,0);var block=BlockPos.containing(p);var box=new AABB(p.x-.35,p.y,p.z-.35,p.x+.35,p.y+1.45,p.z+.35);
   if(owner.position().distanceToSqr(p)>1024||!ctx.world().hasChunkAt(block)||ctx.world().isOutsideBuildHeight(block)||!ctx.world().getWorldBorder().isWithinBounds(block)||!ctx.world().mayInteract(owner,block))continue;
   if(ctx.world().noCollision(null,box)&&ctx.world().getEntities(owner,box,net.minecraft.world.entity.EntitySelector.NO_SPECTATORS).isEmpty()){position=p;break;}
  }
  if(position==null)return false;
  var old=PLACEMENT.get();PLACEMENT.set(position);
  try{
   if(SearchBeaconSummoning.validate(ctx.world(),owner)!=SearchBeaconSummoning.Failure.NONE)return false;
   var spell=(SearchBeacon)ctx.spell();
   return SearchBeaconSummoning.summonFromSpell(ctx.world(),owner,spell.getInitialRange(ctx.level(),ctx.caster()),spell.getAdditionalRangePerItem(ctx.level(),ctx.caster()))!=null;
  }finally{if(old==null)PLACEMENT.remove();else PLACEMENT.set(old);}
 }
}
