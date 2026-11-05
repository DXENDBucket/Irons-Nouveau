package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import dev.ironsnouveau.mixin.ApprenticeLinearAccess;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.spell.edgedancer.EdgeDancerManager;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;
/** Deferred runtime cases; compile alone does not establish inventory/network correctness. */
@GameTestHolder("irons_nouveau_apprentice_evocation_final") @PrefixGameTestTemplate(false)
public final class ApprenticeEvocationFinalGameTests {
 @GameTest(template="empty") public static void missingEquipmentAndWrongRecipientsAreFree(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());var mob=cow(h,4,4);var balance=new AtomicInteger(10000);
  for(var id:java.util.List.of("edge_dancer","call_broom","linear_build")){
   var glyph=part(id);h.assertTrue(glyph!=null&&h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Native ingredient recipe: "+id);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints: "+id);
   apply(h,mob,id,new EntityHitResult(mob),balance);
   apply(h,player,id,new EntityHitResult(player),balance);
   h.assertTrue(balance.get()==10000,"Missing equipment or unsupported actor is free: "+id);
  }h.succeed();
 }
 @GameTest(template="empty") public static void edgeRecastRestoresPhysicalOffhand(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());var balance=new AtomicInteger(10000);
  var sideEdge=BuiltInRegistries.ITEM.get(Locations.id("apprenticecodex","spell_side_edge"));h.assertTrue(sideEdge!=Items.AIR,"Native side edge exists");
  player.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(sideEdge));player.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.DIAMOND,7));
  apply(h,player,"edge_dancer",new EntityHitResult(player),balance);
  h.assertTrue(EdgeDancerManager.hasActiveEdgeDancer(player)&&!player.getOffhandItem().is(Items.DIAMOND)&&balance.get()<10000,"Native mirror replaces physical offhand");
  apply(h,player,"edge_dancer",new EntityHitResult(player),balance);
  h.assertTrue(!EdgeDancerManager.hasActiveEdgeDancer(player)&&player.getOffhandItem().is(Items.DIAMOND)&&player.getOffhandItem().getCount()==7,"Recast restores full offhand without duplicating it");
  h.assertTrue(player.getMainHandItem().is(sideEdge),"Original main hand remains");h.succeed();
 }
 @GameTest(template="empty") public static void lineStopsAtPaidBlockBudget(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());var world=h.getLevel();
  player.setPos(h.absoluteVec(new Vec3(2.5,3,4.5)));player.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.STONE,64));
  var anchor=h.absolutePos(new BlockPos(8,3,4));world.setBlockAndUpdate(anchor,Blocks.STONE.defaultBlockState());
  for(int dx=1;dx<=6;dx++)world.setBlockAndUpdate(anchor.west(dx),Blocks.AIR.defaultBlockState());
  var spell=SpellRegistry.getSpell(Locations.id("apprenticecodex","linear_build"));int blockCost=((ApprenticeLinearAccess)spell).ironsNouveau$cost(player);
  h.assertTrue(blockCost>0,"Fixture requires positive native per-block cost");var balance=new AtomicInteger(spell.getManaCost(1)+2*blockCost);
  var iron=MagicData.getPlayerMagicData(player);iron.setMana(123);
  apply(h,player,"linear_build",new BlockHitResult(anchor.getCenter().add(-.5,0,0),Direction.WEST,anchor,false),balance);
  int placed=0;for(int dx=1;dx<=5;dx++)if(world.getBlockState(anchor.west(dx)).is(Blocks.STONE))placed++;
  h.assertTrue(placed==2&&player.getOffhandItem().getCount()==62,"Exactly two funded blocks consume two materials");
  h.assertTrue(balance.get()==0&&iron.getMana()==123,"Shared account pays startup plus blocks; native Iron account untouched");h.succeed();
 }
}
