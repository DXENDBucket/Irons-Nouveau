package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import jp.aquafactory.apprenticecodex.registry.BlockRegistry;
import jp.aquafactory.apprenticecodex.spell.wizardlamp.WizardlampLanternBlock;
import jp.aquafactory.apprenticecodex.utility.BlockTools;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.*;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.*;
/** Placement is the original native block and event path, using the Ars selected location. */
public final class HolyLightAdapter implements LocationSpellAdapter {
 private final boolean lantern;public HolyLightAdapter(boolean lantern){this.lantern=lantern;}
 public boolean applyAt(Resolution ctx,HitResult hit){
  BlockPos pos;Direction face;
  if(hit instanceof BlockHitResult b&&hit.getType()==HitResult.Type.BLOCK){face=b.getDirection();pos=ctx.world().getBlockState(b.getBlockPos()).canBeReplaced()?b.getBlockPos():b.getBlockPos().relative(face);}
  else if(hit instanceof EntityHitResult e){pos=e.getEntity().blockPosition();face=Direction.UP;}else return false;
  if(!ctx.world().hasChunkAt(pos)||!ctx.world().getWorldBorder().isWithinBounds(pos)||ctx.world().isOutsideBuildHeight(pos)||!ctx.world().getBlockState(pos).canBeReplaced())return false;
  var state=(lantern?BlockRegistry.WIZARDLAMP_LANTERN.get():BlockRegistry.MAGE_LIGHT_TORCH.get()).defaultBlockState();
  if(lantern)state=state.setValue(WizardlampLanternBlock.WATERLOGGED,ctx.world().getFluidState(pos).getType()==Fluids.WATER);
  if(!state.canSurvive(ctx.world(),pos)||!BlockTools.tryPlaceBlockByEntity(ctx.world(),ctx.caster(),pos,state,face))return false;
  ctx.world().playSound(null,pos,SoundEvents.WOOD_PLACE,SoundSource.BLOCKS,1,1);
  var center=pos.getCenter();ctx.world().sendParticles(ParticleTypes.END_ROD,center.x,center.y,center.z,4,.1,.1,.1,.01);ctx.world().sendParticles(ParticleTypes.FIREWORK,center.x,center.y,center.z,2,.1,.1,.1,.02);return true;
 }
}
