package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
import net.minecraft.core.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import java.util.concurrent.atomic.AtomicInteger;
import jp.aquafactory.apprenticecodex.spell.healingbloom.*;
import jp.aquafactory.apprenticecodex.spell.gracedrain.GracedRainCloudEntity;
import jp.aquafactory.apprenticecodex.spell.heavenlyfist.HeavenlyFistFistEntity;
/** Compiled fixtures. Runtime execution is deferred until memory permits. */
@GameTestHolder("irons_nouveau_apprentice_nature") @PrefixGameTestTemplate(false)
public final class ApprenticeNatureGameTests {
 @GameTest(template="empty") public static void recipesAndPlayerOnlySearch(GameTestHelper h){
  for(var id:java.util.List.of("healing_bloom","graced_rain","heavenly_fist","terra_resonance")){
   var glyph=part(id);h.assertTrue(glyph!=null&&h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Scroll recipe: "+id);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints: "+id);
  }
  var mob=cow(h,1,1);var balance=new AtomicInteger(10000);apply(h,mob,"terra_resonance",new EntityHitResult(mob),balance);
  h.assertTrue(balance.get()==10000,"NPC has no player highlight channel and is not charged");h.succeed();
 }
 @GameTest(template="empty") public static void nativeFistImpactAndCleanup(GameTestHelper h){
  var caster=cow(h,1,1);var enemy=cow(h,6,5);tough(enemy);var friend=cow(h,6,6);ally(h,caster,friend);
  var balance=new AtomicInteger(10000);apply(h,caster,"heavenly_fist",new EntityHitResult(enemy),balance);
  var list=h.getLevel().getEntitiesOfClass(HeavenlyFistFistEntity.class,enemy.getBoundingBox().inflate(2));
  h.assertTrue(list.size()==1&&balance.get()<10000&&enemy.getHealth()==200,"Native delayed fist created, initial cast paid");var fist=list.get(0);int paid=balance.get();
  h.runAfterDelay(27,()->{h.assertTrue(enemy.getHealth()<200&&enemy.getActiveEffects().stream().anyMatch(e->e.getDescriptionId().contains("gravity_bound")),"Native impact damages and binds");h.assertTrue(friend.getHealth()==friend.getMaxHealth(),"Core ally remains protected");h.assertTrue(balance.get()==paid,"Impact was prepaid");});
  h.runAfterDelay(34,()->{h.assertTrue(fist.isRemoved(),"Native animation finishes and entity cleans up");h.succeed();});
 }
 @GameTest(template="empty") public static void rainFollowsHealsAndStopsWhenUnfunded(GameTestHelper h){
  var caster=cow(h,1,1);var target=cow(h,5,5);target.setHealth(2);var balance=new AtomicInteger(10000);
  apply(h,caster,"graced_rain",new EntityHitResult(target),balance);
  var list=h.getLevel().getEntitiesOfClass(GracedRainCloudEntity.class,target.getBoundingBox().inflate(7));h.assertTrue(list.size()==1,"Native cloud exists");var cloud=list.get(0);int initial=balance.get();
  target.setPos(target.position().add(2,0,0));
  h.runAfterDelay(22,()->{h.assertTrue(target.getHealth()>2,"Native rain heals followed creature");h.assertTrue(Math.abs(cloud.getX()-target.getX())<.1,"Cloud follows target");h.assertTrue(balance.get()<initial,"Channel pays upkeep");balance.set(0);});
  h.runAfterDelay(36,()->{h.assertTrue(cloud.isRemoved(),"Empty shared mana stops rain");h.succeed();});
 }
 @GameTest(template="empty") public static void bloomOwnerLimitAndSneakingReplacement(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());var balance=new AtomicInteger(10000);var world=h.getLevel();
  var base=h.absolutePos(new BlockPos(5,2,5));world.setBlockAndUpdate(base,Blocks.STONE.defaultBlockState());world.setBlockAndUpdate(base.above(),Blocks.AIR.defaultBlockState());world.setBlockAndUpdate(base.above(2),Blocks.AIR.defaultBlockState());
  var hit=new BlockHitResult(base.getCenter().add(0,.5,0),Direction.UP,base,false);apply(h,player,"healing_bloom",hit,balance);
  var list=world.getEntitiesOfClass(HealingBloomEntity.class,new AABB(base).inflate(3));h.assertTrue(list.size()==1&&HealingBloomManager.hasManagedBloom(player),"Original permanent native bloom registered");var original=list.get(0);int paid=balance.get();
  var next=base.offset(6,0,0);world.setBlockAndUpdate(next,Blocks.STONE.defaultBlockState());world.setBlockAndUpdate(next.above(),Blocks.AIR.defaultBlockState());world.setBlockAndUpdate(next.above(2),Blocks.AIR.defaultBlockState());
  var second=new BlockHitResult(next.getCenter().add(0,.5,0),Direction.UP,next,false);apply(h,player,"healing_bloom",second,balance);
  h.assertTrue(balance.get()==paid,"Second bloom rejected without payment");player.setShiftKeyDown(true);apply(h,player,"healing_bloom",second,balance);
  h.assertTrue(balance.get()<paid&&!original.isAlive(),"Sneaking replaces through native manager");
  h.assertTrue(!dev.ironsnouveau.casting.EffectResources.managed(world.getEntitiesOfClass(HealingBloomEntity.class,new AABB(next).inflate(2)).get(0)),"Permanent bloom is not leased as a temporary payload");h.succeed();
 }
}
