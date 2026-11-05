package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import dev.ironsnouveau.compat.apprentice.*;
import jp.aquafactory.apprenticecodex.spell.silentassassin.SilentAssassinRifleEntity;
import jp.aquafactory.apprenticecodex.spell.lethalassault.LethalAssaultRifleEntity;
import jp.aquafactory.apprenticecodex.spell.fujin.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;
/** Pending integration checks; compile only on memory-constrained workstations. */
@GameTestHolder("irons_nouveau_apprentice_evocation_weapons") @PrefixGameTestTemplate(false)
public final class ApprenticeEvocationWeaponsGameTests {
 @GameTest(template="empty") public static void registrationAndEnemyRejection(GameTestHelper h){
  var caster=cow(h,1,1);var enemy=cow(h,5,5);var mana=new AtomicInteger(10000);
  for(var id:java.util.List.of("silent_assassin","lethal_assault","fujin")){
   var glyph=part(id);h.assertTrue(glyph!=null&&h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Recipe exists: "+id);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"Ability hints exist: "+id);
   apply(h,caster,id,new EntityHitResult(enemy),mana);h.assertTrue(mana.get()==10000,"Enemy cannot become beneficial executor: "+id);
  }h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=24) public static void silentUsesAllyAimAndFullHealthHeadshot(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,3,4);ally(h,caster,actor);caster.setYHeadRot(90);actor.setYRot(90);actor.setYHeadRot(-90);
  var target=h.spawn(EntityType.ZOMBIE,7,3,4);target.setNoAi(true);target.setNoGravity(true);tough(target);
  var d=target.getEyePosition().subtract(actor.getEyePosition());actor.setXRot((float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())));
  var mana=new AtomicInteger(10000);apply(h,caster,"silent_assassin",new EntityHitResult(actor),mana);
  var gun=h.getLevel().getEntitiesOfClass(SilentAssassinRifleEntity.class,actor.getBoundingBox().inflate(4)).get(0);int balance=mana.get();
  h.runAfterDelay(3,()->{h.assertTrue(200-target.getHealth()>25,"Native headshot plus near-full-health bonus from ally position");h.assertTrue(gun.getIsReleased()&&gun.getRecoilTick()>0,"Native fire/recoil sync");h.assertTrue(mana.get()==balance,"One shot charged once");});
  h.runAfterDelay(20,()->{h.assertTrue(gun.isRemoved(),"Native rifle tail cleans up");h.succeed();});
 }
 @GameTest(template="empty",timeoutTicks=10) public static void silentWorksFromPoint(GameTestHelper h){
  var caster=cow(h,1,1);caster.setYHeadRot(-90);var target=cow(h,7,5);tough(target);var point=h.absoluteVec(new Vec3(3,4,5.5));
  var mana=new AtomicInteger(10000);apply(h,caster,"silent_assassin",new BlockHitResult(point,Direction.EAST,BlockPos.containing(point),false),mana);
  h.runAfterDelay(3,()->{h.assertTrue(target.getHealth()<200,"Assisted aim uses point, not remote caster eyes");h.succeed();});
 }
 @GameTest(template="empty") public static void lethalPreservesThreeNativeShots(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,3,4);var target=cow(h,7,4);tough(target);ally(h,caster,actor);actor.setYRot(90);actor.setYHeadRot(-90);
  var mana=new AtomicInteger(10000);apply(h,caster,"lethal_assault",new EntityHitResult(actor),mana);
  var gun=h.getLevel().getEntitiesOfClass(LethalAssaultRifleEntity.class,actor.getBoundingBox().inflate(4)).get(0);int balance=mana.get();
  for(int tick=1;tick<=20;tick++){
   gun.tickOnServer(h.getLevel());
   if(tick==5||tick==8||tick==11)h.assertTrue(gun.getRecoilTick()==2,"Native burst fires at tick "+tick);
  }
  h.assertTrue(gun.isRemoved()&&target.getHealth()<200&&mana.get()==balance,"Native burst hits from ally and expires without extra payment");h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=25) public static void windTracksHeadAndStopsWhenEmpty(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,4,4);ally(h,caster,actor);actor.setYRot(90);actor.setYHeadRot(-90);actor.setXRot(-20);var mana=new AtomicInteger(10000);
  apply(h,caster,"fujin",new EntityHitResult(actor),mana);
  var blade=h.getLevel().getEntitiesOfClass(FujinKatanaEntity.class,actor.getBoundingBox().inflate(4)).get(0);blade.tickCount=10;blade.tickOnServer(h.getLevel());
  var waves=h.getLevel().getEntitiesOfClass(FujinSlashProjectileEntity.class,actor.getBoundingBox().inflate(6));
  h.assertTrue(waves.size()==1&&waves.get(0).getDeltaMovement().x>2&&waves.get(0).getDeltaMovement().y>.5,"Native wind slash follows recipient head yaw and pitch");
  h.assertTrue(CelestialOrigin.managed(waves.get(0))&&waves.get(0).getOwner()==caster,"Child keeps payment owner and ally filter context");
  mana.set(0);h.runAfterDelay(13,()->{h.assertTrue(blade.isRemoved(),"Out of mana removes emitter");h.succeed();});
 }
}
