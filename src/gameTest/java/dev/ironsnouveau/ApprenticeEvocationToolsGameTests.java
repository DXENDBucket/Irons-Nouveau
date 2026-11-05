package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.boundsword.BoundSwordManager;
import jp.aquafactory.apprenticecodex.spell.boundbow.BoundBowManager;
import jp.aquafactory.apprenticecodex.spell.autoturret.AutoTurretEntity;
import dev.ironsnouveau.platform.ApprenticeBoundItems;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;
/** Compiled, not run: native capability, inventory and resource lifecycle integration checks. */
@GameTestHolder("irons_nouveau_apprentice_evocation_tools") @PrefixGameTestTemplate(false)
public final class ApprenticeEvocationToolsGameTests {
 @GameTest(template="empty") public static void registrationAndRejectedRecipients(GameTestHelper h){
  var mob=cow(h,1,1);var mana=new AtomicInteger(10000);
  for(var id:java.util.List.of("auto_turret","companion_trunk","bound_sword","bound_bow")){
   var glyph=part(id);h.assertTrue(glyph!=null&&h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Registered native scroll recipe: "+id);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints: "+id);
   if(!id.equals("auto_turret")){apply(h,mob,id,new EntityHitResult(mob),mana);h.assertTrue(mana.get()==10000,"Unsupported inventory recipient costs nothing");}
  }h.succeed();
 }
 @GameTest(template="empty") public static void nativeWeaponRestorationAndDuplicateRejection(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());var caster=cow(h,1,1);ally(h,caster,player);
  var original=new ItemStack(Items.DIAMOND,7);player.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,original);
  var mana=new AtomicInteger(10000);apply(h,caster,"bound_sword",new EntityHitResult(player),mana);
  var data=Capabilities.getSpellDataOrNull(player);
  h.assertTrue(data.get(CodexSpellStateTypeRegister.BOUND_SWORD_STATE).active&&mana.get()<10000,"NPC caster grants native sword to ally");
  int balance=mana.get();apply(h,caster,"bound_sword",new EntityHitResult(player),mana);h.assertTrue(mana.get()==balance,"Duplicate grant is free");
  BoundSwordManager.deactivate(player,true);
  h.assertTrue(player.getMainHandItem().is(Items.DIAMOND)&&player.getMainHandItem().getCount()==7,"Native manager restores original stack");
  apply(h,caster,"bound_bow",new EntityHitResult(player),mana);
  h.assertTrue(ApprenticeBoundItems.managed(player.getMainHandItem()),"Granted bow uses configured arrow resource");
  BoundBowManager.deactivate(player,true);
  h.assertTrue(player.getMainHandItem().is(Items.DIAMOND)&&player.getMainHandItem().getCount()==7,"Bow restores original stack too");h.succeed();
 }
 @GameTest(template="empty") public static void turretKeepsNativeAmmoAndPaymentAccount(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());h.getLevel().addNewPlayer(player);var mana=new AtomicInteger(10000);
  var pos=h.absolutePos(new BlockPos(5,2,5));h.getLevel().setBlockAndUpdate(pos,Blocks.STONE.defaultBlockState());
  apply(h,player,"auto_turret",new BlockHitResult(pos.getCenter().add(0,.5,0),Direction.UP,pos,false),mana);
  var turrets=h.getLevel().getEntitiesOfClass(AutoTurretEntity.class,new AABB(pos).inflate(2));h.assertTrue(turrets.size()==1,"Native placement creates one turret");
  var turret=turrets.get(0);int paid=mana.get();h.assertTrue(paid<10000&&turret.getOwner()==player,"Placement charged and ownership retained");
  h.assertTrue(turret.tryRestock(player)==AutoTurretEntity.RestockResult.NOT_NEEDED&&mana.get()==paid,"Full magazine is free");
  turret.setRestBulletCount(1);h.assertTrue(turret.tryRestock(player)==AutoTurretEntity.RestockResult.SUCCESS&&mana.get()<paid,"Restock uses original cast account");
  h.assertTrue(turret.getRestBulletCount()==turret.getInitialBulletCount(),"Native magazine replenished");
  turret.setRestBulletCount(1);mana.set(0);h.assertTrue(turret.tryRestock(player)==AutoTurretEntity.RestockResult.INSUFFICIENT_MANA&&turret.getRestBulletCount()==1,"Failed restock changes nothing");
  turret.discard();player.discard();h.succeed();
 }
 @GameTest(template="empty") public static void trunkDismissalUsesNativeStorage(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());h.getLevel().addNewPlayer(player);var mana=new AtomicInteger(10000);
  apply(h,player,"companion_trunk",new EntityHitResult(player),mana);
  var data=Capabilities.getSpellDataOrNull(player);h.assertTrue(data.get(CodexSpellStateTypeRegister.COMPANION_TRUNK_STATE).active,"Native trunk activated");
  var storage=Capabilities.getCompanionTrunkInventoryOrNull(player);h.assertTrue(storage!=null&&storage.isEmpty(),"Native storage attached");
  storage.getHandler().setStackInSlot(0,new ItemStack(Items.DIAMOND,3));
  var trunk=h.getLevel().getEntity(data.get(CodexSpellStateTypeRegister.COMPANION_TRUNK_STATE).getTrunkUuid());trunk.setPos(player.position().add(1,0,0));
  int balance=mana.get();apply(h,player,"companion_trunk",new EntityHitResult(player),mana);
  h.assertTrue(data.get(CodexSpellStateTypeRegister.COMPANION_TRUNK_STATE).active&&storage.getHandler().getStackInSlot(0).getCount()==3&&mana.get()==balance,"Loaded nearby trunk refuses dismissal without losing items or charging");
  storage.getHandler().setStackInSlot(0,ItemStack.EMPTY);
  apply(h,player,"companion_trunk",new EntityHitResult(player),mana);
  h.assertTrue(!data.get(CodexSpellStateTypeRegister.COMPANION_TRUNK_STATE).active,"Empty trunk dismissed through native manager");player.discard();h.succeed();
 }
}
