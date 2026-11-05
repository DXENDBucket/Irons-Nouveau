package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.ironsnouveau.glyph.*;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.platform.Locations;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class ApprenticeFireCases {
 static void tough(LivingEntity e){e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);e.setHealth(200);}
 static void apply(GameTestHelper h,LivingEntity caster,String id,HitResult target,AtomicInteger mana){
  var glyph=(BridgeGlyph)part(id);var ctx=context(h,caster,new Spell(MethodTouch.INSTANCE,glyph),mana);
  glyph.onResolve(target,h.getLevel(),caster,new SpellStats.Builder().build(),ctx,new SpellResolver(ctx));
 }
 static void ally(GameTestHelper h,LivingEntity a,LivingEntity b){var board=h.getLevel().getScoreboard();var team=board.addPlayerTeam("fire"+a.getId());board.addPlayerToTeam(a.getStringUUID(),team);board.addPlayerToTeam(b.getStringUUID(),team);}
 public static void registration(GameTestHelper h){
  for(var id:List.of("magic_spear","artisan_smash","artisan_smash_projectile","catch_flame","combustion_jet","thermal_process","thermal_slice")){
   var glyph=part(id);h.assertTrue(glyph!=null,"Registered "+id);
   h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Real scroll recipe "+id);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI tags "+id);
  }h.succeed();
 }
 public static void catchFlame(GameTestHelper h){
  var caster=cow(h,1,1);var target=cow(h,6,6);tough(target);var mana=new AtomicInteger(10000);
  apply(h,caster,"catch_flame",new EntityHitResult(target),mana);
  h.assertTrue(target.getHealth()<200&&target.getRemainingFireTicks()>0,"Native point ignition damages and burns remote target");
  int paid=mana.get();apply(h,caster,"catch_flame",new EntityHitResult(caster),mana);h.assertTrue(paid==mana.get(),"Friendly direct target not charged");
  var effects=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.catchflame.CatchFlameImpactEntity.class,target.getBoundingBox().inflate(2));
  h.assertTrue(!effects.isEmpty(),"Native impact visual spawned at selected target");h.succeed();
 }
 public static void jet(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,4,4);var target=cow(h,7,4);tough(target);ally(h,caster,actor);
  actor.setYRot(90);actor.setYHeadRot(-90);var mana=new AtomicInteger(10000);
  apply(h,caster,"combustion_jet",new EntityHitResult(target),mana);h.assertTrue(mana.get()==10000,"Enemy cannot execute fire wave");
  apply(h,caster,"combustion_jet",new EntityHitResult(actor),mana);
  var waves=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.combustionjet.CombustionJetWaveEntity.class,actor.getBoundingBox().inflate(3));
  h.assertTrue(waves.size()==1&&waves.get(0).getOwner()==caster&&waves.get(0).getDeltaMovement().x>2,"Native wave uses ally head and original damage owner");
  h.runAfterDelay(8,()->{h.assertTrue(target.getHealth()<200,"Native swept fire wave deals damage");h.succeed();});
 }
 public static void smash(GameTestHelper h){
  var caster=cow(h,2,2);caster.setYRot(-90);caster.setYHeadRot(-90);var mana=new AtomicInteger(10000);
  apply(h,caster,"artisan_smash",new EntityHitResult(caster),mana);
  var launchers=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.artisansmash.ArtisanSmashLauncherEntity.class,caster.getBoundingBox().inflate(3));
  var shells=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.artisansmash.ArtisanSmashShellEntity.class,caster.getBoundingBox().inflate(4));
  h.assertTrue(launchers.size()==1&&launchers.get(0).getIsReleased()&&launchers.get(0).getRecoilTick()==10,"Native launcher fires and keeps recoil animation");
  h.assertTrue(shells.size()==1&&shells.get(0).getOwner()==caster&&EffectResources.managed(shells.get(0)),"Native shell retains owner and lease");
  h.assertTrue(shells.get(0).getDeltaMovement().x>0&&shells.get(0).getDeltaMovement().y>0,"Native launcher upward ballistic offset");
  h.runAfterDelay(16,()->{h.assertTrue(launchers.get(0).isRemoved(),"Launcher cleans up after recoil");h.succeed();});
 }
 public static void processPoint(GameTestHelper h){
  var caster=cow(h,1,1);caster.setYRot(-90);caster.setYHeadRot(-90);var start=caster.position();var target=cow(h,6,5);tough(target);
  var origin=h.absoluteVec(new Vec3(3,3.8,5.5));var hit=new BlockHitResult(origin,Direction.EAST,BlockPos.containing(origin),false);
  var item=new net.minecraft.world.entity.item.ItemEntity(h.getLevel(),origin.x+1,origin.y,origin.z,new ItemStack(Items.RAW_IRON));item.setNoGravity(true);item.setDeltaMovement(Vec3.ZERO);h.getLevel().addFreshEntity(item);
  var mana=new AtomicInteger(10000);apply(h,caster,"thermal_process",hit,mana);
  var beams=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.thermalprocess.ThermalProcessThrowerEntity.class,new AABB(origin,origin).inflate(2));
  h.assertTrue(beams.size()==1,"Position channel creates native thrower");var beam=beams.get(0);int initial=mana.get();
  h.runAfterDelay(24,()->{
   h.assertTrue(target.getHealth()<200,"Fixed-origin native beam damages along direction");
   h.assertTrue(item.getItem().is(Items.IRON_INGOT),"Native thermal item processing: item="+item.getItem()+", removed="+item.isRemoved()+", pos="+item.position()+", emitter="+beam.position()+", age="+beam.tickCount);
   h.assertTrue(mana.get()<initial,"Continuous beam pays upkeep");h.assertTrue(caster.position().distanceToSqr(start)<.001,"Point beam does not move caster");mana.set(0);
  });
  h.runAfterDelay(34,()->{h.assertTrue(beam.isRemoved(),"Empty mana ends channel");h.succeed();});
 }
 public static void processAlly(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,4,4);ally(h,caster,actor);actor.setYRot(0);actor.setYHeadRot(-90);
  apply(h,caster,"thermal_process",new EntityHitResult(actor),new AtomicInteger(10000));
  var beams=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.thermalprocess.ThermalProcessThrowerEntity.class,actor.getBoundingBox().inflate(3));
  h.assertTrue(beams.size()==1,"Ally native emitter exists");var beam=beams.get(0);
  h.runAfterDelay(3,()->{h.assertTrue(Math.abs(beam.getYRot()+90)<1,"Follows head rather than body yaw");actor.setYHeadRot(90);});
  h.runAfterDelay(6,()->{h.assertTrue(Math.abs(beam.getYRot()-90)<1,"Live ally rotation updates beam");actor.discard();});
  h.runAfterDelay(9,()->{h.assertTrue(beam.isRemoved(),"Executor loss ends channel");h.succeed();});
 }
 public static void slice(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,3,4);var target=cow(h,8,4);tough(target);ally(h,caster,actor);
  actor.setYRot(90);actor.setYHeadRot(-90);var start=actor.position();apply(h,caster,"thermal_slice",new EntityHitResult(actor),new AtomicInteger(10000));
  h.runAfterDelay(7,()->{
   h.assertTrue(actor.getX()-start.x>3,"NPC ally executes native-distance dash");
   h.assertTrue(target.getHealth()<200,"Native blade hits after dash");
   h.assertTrue(target.getActiveEffects().stream().anyMatch(e->e.getDescriptionId().contains("thermal_sundered")),"Native fire-resistance debuff retained");h.succeed();
  });
 }
 public static void spearBurst(GameTestHelper h){projectile(h,true);}
 public static void shellBurst(GameTestHelper h){projectile(h,false);}
 static void projectile(GameTestHelper h,boolean spear){
  var caster=cow(h,4,4);var form=part(spear?"magic_spear":"artisan_smash_projectile");
  new SpellResolver(context(h,caster,new Spell(MethodSelf.INSTANCE,com.hollingsworth.arsnouveau.common.spell.effect.EffectOrbit.INSTANCE,form),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
  var list=h.getLevel().getEntitiesOfClass(net.minecraft.world.entity.projectile.Projectile.class,caster.getBoundingBox().inflate(8),e->e instanceof FireProjectileState);
  h.assertTrue(!list.isEmpty(),"Orbit creates native fire payload");var entity=list.get(0);var state=(FireProjectileState)entity;
  h.assertTrue(state.ironsNouveau$arsDriven(),"Ars owns orbit movement");
  h.runAfterDelay(5,()->{state.ironsNouveau$hit(new BlockHitResult(entity.position(),Direction.UP,entity.blockPosition(),false));state.ironsNouveau$arsDriven(false);});
  h.runAfterDelay(8,()->h.assertTrue(!entity.isRemoved(),"Native burst animation survives impact"));
  h.runAfterDelay(23,()->{h.assertTrue(entity.isRemoved(),"Native burst eventually cleans up");h.succeed();});
 }
}
