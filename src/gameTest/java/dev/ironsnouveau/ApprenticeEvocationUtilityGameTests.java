package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.casting.EffectResources;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.tirovolley.TiroVolleyMusketEntity;
import jp.aquafactory.apprenticecodex.spell.searchbeacon.SearchBeaconEntity;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;
/** Compiled integration cases. Execution intentionally deferred on memory-constrained workstation. */
@GameTestHolder("irons_nouveau_apprentice_evocation_utility") @PrefixGameTestTemplate(false)
public final class ApprenticeEvocationUtilityGameTests {
 @GameTest(template="empty") public static void recipesAndUnsupportedCasters(GameTestHelper h){
  var caster=cow(h,1,1);var enemy=cow(h,5,5);var mana=new AtomicInteger(10000);
  for(var id:java.util.List.of("tiro_volley","search_beacon","tamers_pocket")){
   var glyph=part(id);h.assertTrue(glyph!=null&&h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Recipe and glyph: "+id);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"Ability hints: "+id);
   apply(h,caster,id,new EntityHitResult(enemy),mana);h.assertTrue(mana.get()==10000,"Rejected target/player-only use costs nothing");
  }h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=40) public static void volleyUsesAllyAndFinishesPaidMuskets(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,6,5);ally(h,caster,actor);actor.setYHeadRot(-90);actor.setYRot(90);var target=cow(h,10,5);tough(target);
  var mana=new AtomicInteger(10000);apply(h,caster,"tiro_volley",new EntityHitResult(actor),mana);
  h.runAfterDelay(3,()->{var guns=h.getLevel().getEntitiesOfClass(TiroVolleyMusketEntity.class,actor.getBoundingBox().inflate(8));h.assertTrue(!guns.isEmpty(),"Native muskets spawned");for(var gun:guns)h.assertTrue(gun.getOwner()==caster&&CelestialOrigin.managed(gun)&&gun.position().x>actor.position().x,"Owner is payer; formation follows ally head");mana.set(0);});
  h.runAfterDelay(35,()->{h.assertTrue(target.getHealth()<200,"Already paid musket finishes after empty mana");h.assertTrue(h.getLevel().getEntitiesOfClass(TiroVolleyMusketEntity.class,actor.getBoundingBox().inflate(16)).isEmpty(),"Native recoil removes emitted weapons, no more spawns");h.succeed();});
 }
 @GameTest(template="empty") public static void beaconPlacementOwnershipAndDuplicate(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());h.getLevel().addNewPlayer(player);var mana=new AtomicInteger(10000);
  var p=h.absolutePos(new BlockPos(5,2,5));h.getLevel().setBlockAndUpdate(p,Blocks.STONE.defaultBlockState());var hit=new BlockHitResult(p.getCenter().add(0,.5,0),Direction.UP,p,false);
  apply(h,player,"search_beacon",hit,mana);var list=h.getLevel().getEntitiesOfClass(SearchBeaconEntity.class,new AABB(p).inflate(3));
  h.assertTrue(list.size()==1&&list.get(0).getOwnerName().equals(player.getName().getString()),"Native beacon at Ars hit owned by payer");h.assertTrue(!EffectResources.managed(list.get(0)),"Permanent native device is not leased");
  int balance=mana.get();apply(h,player,"search_beacon",hit,mana);h.assertTrue(balance==mana.get(),"Duplicate beacon rejected without cost");list.get(0).discard();player.discard();h.succeed();
 }
 @GameTest(template="empty",timeoutTicks=10) public static void pocketRejectsOthersAndStoresNativePet(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());h.getLevel().addNewPlayer(player);var wolf=h.spawn(EntityType.WOLF,4,3,4);var mana=new AtomicInteger(10000);
  apply(h,player,"tamers_pocket",new EntityHitResult(wolf),mana);h.assertTrue(!wolf.isRemoved()&&mana.get()==10000,"Cannot steal untamed animal");
  wolf.setTame(true,true);wolf.setOwnerUUID(player.getUUID());wolf.setHealth(7);
  apply(h,player,"tamers_pocket",new EntityHitResult(wolf),mana);
  var state=Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.TAMERS_POCKET_STATE);
  h.assertTrue(wolf.isRemoved()&&state.getStoredPetCount()==1&&mana.get()<10000,"Native permanent storage captures owned pet");
  h.assertTrue(!state.getStoredPetsSnapshot().isEmpty(),"Native snapshot retained");
  var center=h.absolutePos(new BlockPos(5,2,5));for(int x=-8;x<=8;x++)for(int z=-8;z<=8;z++)h.getLevel().setBlockAndUpdate(center.offset(x,0,z),Blocks.STONE.defaultBlockState());
  h.runAfterDelay(2,()->{
   apply(h,player,"tamers_pocket",new BlockHitResult(center.getCenter().add(0,.5,0),Direction.UP,center,false),mana);
   h.assertTrue(Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.TAMERS_POCKET_STATE).getStoredPetCount()==0,"Native deployment removes successful snapshot");
   var restored=h.getLevel().getEntity(wolf.getUUID());h.assertTrue(restored instanceof net.minecraft.world.entity.animal.Wolf pet&&pet.isOwnedBy(player)&&pet.getHealth()==7&&!EffectResources.managed(pet),"Restored real pet retains owner and health, no temporary lease");
   if(restored!=null)restored.discard();player.discard();h.succeed();
  });
 }
}
