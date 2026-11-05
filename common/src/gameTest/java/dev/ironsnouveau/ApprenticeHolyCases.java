package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.glyph.*;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.spell.sacredarrow.SacredArrowEntity;
import jp.aquafactory.apprenticecodex.registry.BlockRegistry;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class ApprenticeHolyCases {
 static void face(LivingEntity e){e.setYRot(-90);e.setYHeadRot(-90);e.setXRot(0);}
 static void apply(GameTestHelper h,LivingEntity caster,String id,HitResult hit,AtomicInteger mana){ApprenticeFireCases.apply(h,caster,id,hit,mana);}
 static List<SacredArrowEntity> arrows(GameTestHelper h,LivingEntity caster){return h.getLevel().getEntitiesOfClass(SacredArrowEntity.class,caster.getBoundingBox().inflate(20)).stream().filter(e->e.getOwner()==caster).toList();}
 public static void registration(GameTestHelper h){
  for(var id:List.of("sacred_arrow","mage_light","wizardlamp","sense_evil")){
   var glyph=part(id);h.assertTrue(glyph!=null&&glyph.getLocalizationKey().equals("spell.apprenticecodex."+id),"Native name key retained "+id);
   h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Actual scroll recipe "+id);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"Instinct hints "+id);
  }
  h.assertTrue(part("sacred_arrow") instanceof NativeFormAugment,"Arrow replaces projectiles");
  h.assertTrue(!((BridgeGlyph)part("sense_evil")).nativeSelf(),"Detection no longer uses generic self fallback");h.succeed();
 }
 public static void lights(GameTestHelper h){
  var caster=cow(h,1,1);var mana=new AtomicInteger(10000);var base=new BlockPos(3,2,4);h.setBlock(base,Blocks.STONE);
  var pos=h.absolutePos(base);apply(h,caster,"mage_light",new BlockHitResult(pos.getCenter().add(0,.5,0),Direction.UP,pos,false),mana);
  var at=pos.above();h.assertTrue(h.getLevel().getBlockState(at).is(BlockRegistry.MAGE_LIGHT_TORCH.get()),"Native light block placed");
  h.assertTrue(h.getLevel().getBlockEntity(at) instanceof jp.aquafactory.apprenticecodex.spell.magelight.MageLightTorchBlockEntity,"Native block entity renderer path retained");
  h.assertTrue(h.getLevel().getBlockState(at).getLightEmission()==15,"Native light emission");
  h.assertTrue(mana.get()==10000-SpellRegistry.getSpell(Locations.id("apprenticecodex:mage_light")).getManaCost(1),"Successful placement charged exactly once");
  int paid=mana.get();h.setBlock(base.above(),Blocks.OBSIDIAN);apply(h,caster,"mage_light",new BlockHitResult(pos.getCenter(),Direction.UP,pos,false),mana);h.assertTrue(mana.get()==paid&&h.getLevel().getBlockState(at).is(Blocks.OBSIDIAN),"Blocked placement neither overwrites nor charges");
  var water=new BlockPos(6,3,4);h.setBlock(water,Blocks.WATER);var wet=h.absolutePos(water);
  apply(h,caster,"wizardlamp",new BlockHitResult(wet.getCenter(),Direction.UP,wet,false),mana);
  var state=h.getLevel().getBlockState(wet);h.assertTrue(state.is(BlockRegistry.WIZARDLAMP_LANTERN.get())&&state.getValue(jp.aquafactory.apprenticecodex.spell.wizardlamp.WizardlampLanternBlock.WATERLOGGED),"Native waterlogged floating lantern");
  h.assertTrue(h.getLevel().getBlockEntity(wet) instanceof jp.aquafactory.apprenticecodex.spell.wizardlamp.WizardlampLanternBlockEntity,"Native lantern block entity retained");h.succeed();
 }
 public static void permissions(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());var mana=new AtomicInteger(10000);player.getAbilities().mayBuild=false;
  var floor=new BlockPos(4,2,4);h.setBlock(floor,Blocks.STONE);var pos=h.absolutePos(floor);
  apply(h,player,"mage_light",new BlockHitResult(pos.getCenter(),Direction.UP,pos,false),mana);
  h.assertTrue(mana.get()==10000&&h.getLevel().getBlockState(pos.above()).isAir(),"Native player placement permissions reject unpaid");h.succeed();
 }
 public static void sense(GameTestHelper h){
  var packets=new AtomicInteger();var viewer=HolyTestPlatform.player(h,packets);var mana=new AtomicInteger(10000);
  var zombie=h.spawn(EntityType.ZOMBIE,5,3,5);zombie.setNoAi(true);zombie.setNoGravity(true);
  var pos=new BlockPos(7,3,5);h.setBlock(pos,Blocks.SPAWNER);var spawner=(net.minecraft.world.level.block.entity.SpawnerBlockEntity)h.getBlockEntity(pos);
  spawner.getSpawner().setEntityId(EntityType.SKELETON,h.getLevel(),h.getLevel().random,h.absolutePos(pos));
  var glyph=(BridgeGlyph)part("sense_evil");var ctx=context(h,viewer,new Spell(MethodSelf.INSTANCE,glyph),mana);
  var resolution=new dev.ironsnouveau.bridge.Resolution(h.getLevel(),dev.arsconflux.api.context.CastContext.of(ctx,new EntityHitResult(viewer),null),SpellRegistry.getSpell(glyph.definition().spellId()),glyph.definition(),new SpellStats.Builder().build());
  var results=SenseEvilAdapter.collect(resolution,viewer,viewer.getBoundingBox().getCenter());
  h.assertTrue(results.stream().anyMatch(t->t.position().distanceTo(zombie.getBoundingBox().getCenter())<.01),"Native undead collection");
  h.assertTrue(results.stream().anyMatch(t->t.position().distanceTo(h.absolutePos(pos).getCenter())<.01),"Native spawner collection");
  int before=packets.get();apply(h,viewer,"sense_evil",new EntityHitResult(viewer),mana);
  h.assertTrue(packets.get()>before&&mana.get()<10000,"Native detection packet sent and successful scan charged");
  var cow=cow(h,3,3);int paid=mana.get();apply(h,viewer,"sense_evil",new EntityHitResult(cow),mana);h.assertTrue(mana.get()==paid,"Non-player recipient fails unpaid");h.succeed();
 }
 public static void normalArrow(GameTestHelper h){
  var caster=cow(h,1,4);face(caster);var target=cow(h,6,4);caster.setPos(caster.position().add(0,80,0));target.setPos(target.position().add(0,80,0));ApprenticeFireCases.tough(target);var hits=new AtomicInteger();
  new SpellResolver(context(h,caster,new Spell(MethodProjectile.INSTANCE,part("sacred_arrow"),ApprenticeLightningCases.probe(hits)),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
  h.runAfterDelay(7,()->{h.assertTrue(target.getHealth()<200&&HolyPlatform.marked(target)&&hits.get()==1,"Native normal arrow damage, Sacred Sign and continuation: health="+target.getHealth()+" mark="+HolyPlatform.marked(target)+" hits="+hits.get());h.succeed();});
 }
 public static void chasingArrow(GameTestHelper h){
  var caster=cow(h,1,4);face(caster);var side=cow(h,5,4);var main=cow(h,11,4);ApprenticeFireCases.tough(side);ApprenticeFireCases.tough(main);HolyTestPlatform.mark(main);
  for(int y=3;y<=5;y++)for(int z=3;z<=5;z++)h.setBlock(new BlockPos(8,y,z),Blocks.STONE);
  var hits=new AtomicInteger();new SpellResolver(context(h,caster,new Spell(MethodProjectile.INSTANCE,part("sacred_arrow"),ApprenticeLightningCases.probe(hits)),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
  h.assertTrue(arrows(h,caster).size()==1&&arrows(h,caster).get(0).isChasing(),"Native marked target selected, owned="+arrows(h,caster).size()+" chasing="+arrows(h,caster).stream().map(SacredArrowEntity::isChasing).toList());
  h.runAfterDelay(10,()->{h.assertTrue(main.getHealth()<200&&side.getHealth()<200&&200-main.getHealth()>(200-side.getHealth())*3.5,"Native primary versus 25 percent transit damage");h.assertTrue(!HolyPlatform.marked(side)&&hits.get()==2,"Tracking arrow crosses blocks, does not mark transit targets, and resumes on both successful hits");h.succeed();});
 }
 public static void failedDamage(GameTestHelper h){
  var caster=cow(h,1,4);face(caster);var target=cow(h,5,4);target.setInvulnerable(true);var hits=new AtomicInteger();
  new SpellResolver(context(h,caster,new Spell(MethodProjectile.INSTANCE,part("sacred_arrow"),ApprenticeLightningCases.probe(hits)),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
  h.runAfterDelay(7,()->{h.assertTrue(hits.get()==0&&!HolyPlatform.marked(target),"Failed damage has neither mark nor Ars continuation");h.succeed();});
 }
 public static void orbit(GameTestHelper h){
  var caster=cow(h,4,4);new SpellResolver(context(h,caster,new Spell(MethodSelf.INSTANCE,com.hollingsworth.arsnouveau.common.spell.effect.EffectOrbit.INSTANCE,part("sacred_arrow")),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
  var list=arrows(h,caster);h.assertTrue(!list.isEmpty(),"Native sacred arrows replace orbit");var arrow=list.get(0);var start=arrow.position();
  h.runAfterDelay(6,()->{var state=(SacredArrowState)(Object)arrow;h.assertTrue(state.ironsNouveau$arsDriven()&&state.confluxTrajectory()!=null&&arrow.position().distanceToSqr(start)>.01,"Ars orbit is sole motion driver");caster.discard();});
  h.runAfterDelay(10,()->{h.assertTrue(arrow.isRemoved(),"Owner loss cleans up special arrow");h.succeed();});
 }
 public static void speedAndSelection(GameTestHelper h){
  var caster=cow(h,1,4);face(caster);var target=cow(h,13,4);caster.setPos(caster.position().add(0,160,0));target.setPos(target.position().add(0,160,0));HolyTestPlatform.mark(target);var form=part("sacred_arrow");
  var driver=new SacredArrowExecution(h.getLevel());var origin=caster.getEyePosition();var plan=new CastPlan(form.getRegistryName(),Locations.id("apprenticecodex:sacred_arrow"),1,100,new CastModifiers(0,1.7),60);
  var session=new CastSession(h.getLevel(),caster,plan,AimSource.fixed(new CastAim(origin,new Vec3(1,0,0),null)),driver,ignored->{});
  h.assertTrue(CastSessions.start(session),"Native chasing speed test starts");var arrow=arrows(h,caster).get(0);
  h.runAfterDelay(2,()->{h.assertTrue(Math.abs(arrow.getDeltaMovement().length()-3.4)<.01,"Acceleration survives native homing updates");session.finish(CastSession.EndReason.COMPLETED);h.succeed();});
 }
}
