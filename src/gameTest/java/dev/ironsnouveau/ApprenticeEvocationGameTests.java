package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.mixin.ApprenticeArcherBowAccess;
import jp.aquafactory.apprenticecodex.spell.archermultiple.*;
import jp.aquafactory.apprenticecodex.spell.featherrush.*;
import jp.aquafactory.apprenticecodex.spell.precisionjack.PrecisionJackKnifeEntity;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;
/** Pending runtime checks: compile only while the workstation is memory-constrained. */
@GameTestHolder("irons_nouveau_apprentice_evocation") @PrefixGameTestTemplate(false)
public final class ApprenticeEvocationGameTests {
 @GameTest(template="empty") public static void registrationAndRecipes(GameTestHelper h){
  for(var id:java.util.List.of("archer_multiple","feather_rush","feather_rush_projectile","slash_blade","precision_jack")){
   var glyph=part(id);h.assertTrue(glyph!=null,"Registered "+id);
   h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Native scroll recipe "+id);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints "+id);
  }h.succeed();
 }
 @GameTest(template="empty") public static void bowLifecycleAndDuplicatePayment(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,4,4);ally(h,caster,actor);var mana=new AtomicInteger(10000);
  apply(h,caster,"archer_multiple",new EntityHitResult(actor),mana);
  var bows=h.getLevel().getEntitiesOfClass(ArcherMultipleBowEntity.class,actor.getBoundingBox().inflate(8));
  h.assertTrue(bows.size()==4,"Four native bows on non-player recipient");
  int paid=mana.get();h.assertTrue(paid<10000,"Startup paid");
  apply(h,caster,"archer_multiple",new EntityHitResult(actor),mana);h.assertTrue(mana.get()==paid,"Duplicate rejected free");
  var bow=bows.get(0);h.assertTrue(ArcherMultipleManager.validate(bow)==ArcherMultipleManager.ValidationResult.ACTIVE,"No native recast required");
  ((ApprenticeArcherBowAccess)bow).ironsNouveau$expiry(h.getLevel().getGameTime());
  bow.tickOnServer(h.getLevel());h.assertTrue(bow.isRemoved(),"Native expiry discards bow");h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=25) public static void knifeUsesAllyHeadAndKeepsLootState(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,4,4);var target=cow(h,5,4);tough(target);ally(h,caster,actor);
  actor.setYRot(90);actor.setYHeadRot(-90);var mana=new AtomicInteger(10000);
  apply(h,caster,"precision_jack",new EntityHitResult(target),mana);h.assertTrue(mana.get()==10000,"Hostile executor rejected free");
  apply(h,caster,"precision_jack",new EntityHitResult(actor),mana);
  var knives=h.getLevel().getEntitiesOfClass(PrecisionJackKnifeEntity.class,actor.getBoundingBox().inflate(3));
  h.assertTrue(knives.size()==1&&knives.get(0).getOwner()==caster&&knives.get(0).getLootingBonus()>0,"Original source and native loot state");
  h.runAfterDelay(3,()->{h.assertTrue(target.getHealth()<200,"Knife strikes in ally head direction");h.succeed();});
 }
 @GameTest(template="empty",timeoutTicks=45) public static void feathersTurnFromAllyAndStopOnEmptyMana(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,4,4);ally(h,caster,actor);actor.setYHeadRot(-90);caster.setYHeadRot(90);
  var mana=new AtomicInteger(10000);apply(h,caster,"feather_rush",new EntityHitResult(actor),mana);
  h.runAfterDelay(22,()->{
   var feathers=h.getLevel().getEntitiesOfClass(FeatherRushProjectileEntity.class,actor.getBoundingBox().inflate(50));
   h.assertTrue(feathers.stream().anyMatch(e->e.getOwner()==caster&&e.getDeltaMovement().x>1),"Native feathers turn toward actual recipient heading");
   mana.set(0);
  });
  h.runAfterDelay(34,()->{h.assertTrue(h.getLevel().getEntitiesOfClass(FeatherRushWingEntity.class,actor.getBoundingBox().inflate(8)).isEmpty(),"Wing released when upkeep fails");h.succeed();});
 }
 @GameTest(template="empty",timeoutTicks=10) public static void singleFeatherHasNoBackwardPhase(GameTestHelper h){
  var caster=cow(h,2,2);var feather=new FeatherRushProjectileEntity(jp.aquafactory.apprenticecodex.registry.EntityRegistry.FEATHER_RUSH_PROJECTILE.get(),h.getLevel(),caster);
  feather.setPos(caster.getEyePosition());((FeatherFlight)feather).ironsNouveau$straight(new Vec3(1,0,0),2);h.getLevel().addFreshEntity(feather);
  caster.setYHeadRot(90);
  h.runAfterDelay(2,()->{h.assertTrue(feather.getDeltaMovement().x>3,"Straight feather preserves carrier heading and speed");feather.discard();h.succeed();});
 }
}
