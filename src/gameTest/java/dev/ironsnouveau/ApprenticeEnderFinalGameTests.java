package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.servantgaze.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;
/** Compiled only: these require the optional native mod and a server when memory permits. */
@GameTestHolder("irons_nouveau_apprentice_ender_final") @PrefixGameTestTemplate(false)
public final class ApprenticeEnderFinalGameTests {
    @GameTest(template="empty") public static void unsupportedRecipientsAndMissingMirrorAreFree(GameTestHelper h){
        var mob=cow(h,2,2);var mana=new AtomicInteger(10000);
        for(String id:java.util.List.of("mantis_leap","demicreator_wings","anchor_blink","servant_gaze","quick_blink")){
            apply(h,mob,id,new EntityHitResult(mob),mana);
            h.assertTrue(mana.get()==10000,"NPC-only unsupported path is free: "+id);
        }
        var player=HolyTestPlatform.player(h,new AtomicInteger());
        apply(h,player,"anchor_blink",new EntityHitResult(player),mana);
        h.assertTrue(mana.get()==10000,"No generated mirror: no dagger and no charge");h.succeed();
    }
    @GameTest(template="empty") public static void quickBlinkCooldownIsPerUse(GameTestHelper h){
        var spell=io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(dev.ironsnouveau.platform.Locations.id("apprenticecodex:quick_blink"));
        var adapter=new QuickBlinkAdapter();
        for(int level=1;level<=3;level++)h.assertTrue(RecastCooldowns.perShot(240,adapter.cooldownShots(spell,level,null))==240/(level+1),"12s divided into 2/3/4 uses");
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30) public static void tunnelTickerRestoresStoredBlock(GameTestHelper h){
        var player=HolyTestPlatform.player(h,new AtomicInteger());
        var pos=h.absolutePos(new BlockPos(4,3,4));h.getLevel().setBlockAndUpdate(pos,Blocks.STONE.defaultBlockState());
        var mana=new AtomicInteger(10000);
        apply(h,player,"rift_hole",new BlockHitResult(pos.getCenter(),Direction.WEST,pos,false),mana);
        var block=h.getLevel().getBlockEntity(pos);
        h.assertTrue(block instanceof jp.aquafactory.apprenticecodex.spell.rifthole.RiftHoleBlockEntity && mana.get()<10000,"Native tunnel created");
        block.getPersistentData().putLong("irons_nouveau_rift_expiry",h.getLevel().getGameTime()+1);
        h.runAfterDelay(3,()->{h.assertTrue(h.getLevel().getBlockState(pos).is(Blocks.STONE),"Installed ticker restores original block");h.succeed();});
    }
    @GameTest(template="empty") public static void mantisStartsNativeMovementAndClientSync(GameTestHelper h){
        var packets=new AtomicInteger();var player=HolyTestPlatform.player(h,packets);player.setYRot(-90);player.setYHeadRot(-90);
        var mana=new AtomicInteger(10000);apply(h,player,"mantis_leap",new EntityHitResult(player),mana);
        var state=Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.MANTIS_LEAP_STATE);
        h.assertTrue(state.totalTicks>0 && state.bladeEntityId>=0 && packets.get()>0 && mana.get()<10000,"Native leap, blade, packet and payment");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30) public static void wingsCleanUpNativeFlight(GameTestHelper h){
        var player=HolyTestPlatform.player(h,new AtomicInteger());h.getLevel().addNewPlayer(player);
        apply(h,player,"demicreator_wings",new EntityHitResult(player),new AtomicInteger(10000));
        var state=Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.DEMICREATOR_WINGS_STATE);
        h.assertTrue(state.active && player.getAbilities().mayfly,"Native flight granted");
        h.getLevel().getEntity(state.coreEntityId).discard();
        h.runAfterDelay(4,()->{h.assertTrue(!player.getAbilities().mayfly && !state.active,"Native event clears flight after core disappears");player.discard();h.succeed();});
    }
    @GameTest(template="empty") public static void servantRetainsAccountAndDoesNotNeedRecast(GameTestHelper h)throws Exception{
        var caster=cow(h,1,1);var actor=HolyTestPlatform.player(h,new AtomicInteger());h.getLevel().addNewPlayer(actor);ally(h,caster,actor);
        var mana=new AtomicInteger(10000);apply(h,caster,"servant_gaze",new EntityHitResult(actor),mana);
        var staffs=h.getLevel().getEntitiesOfClass(ServantGazeStaffEntity.class,actor.getBoundingBox().inflate(4));
        h.assertTrue(staffs.size()==1 && ServantGazeManager.validate(staffs.get(0))==ServantGazeManager.ValidationResult.ACTIVE,"Managed native staff active without recast");
        var staff=staffs.get(0);int paid=mana.get();apply(h,caster,"servant_gaze",new EntityHitResult(actor),mana);
        h.assertTrue(mana.get()==paid,"Duplicate staff rejected without charging");
        var zombie=EntityType.ZOMBIE.create(h.getLevel());zombie.setPos(actor.position().add(2,0,0));zombie.setNoAi(true);zombie.setTarget(actor);h.getLevel().addFreshEntity(zombie);
        var select=ServantGazeStaffEntity.class.getDeclaredMethod("selectTargets",net.minecraft.server.level.ServerLevel.class,net.minecraft.server.level.ServerPlayer.class);select.setAccessible(true);select.invoke(staff,h.getLevel(),actor);
        h.assertTrue(mana.get()<paid,"Native selection spends original caster account");
        staff.onAntiMagic(io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(actor));
        h.assertTrue(staff.isRemoved(),"Native anti-magic removes managed staff");actor.discard();h.succeed();
    }
}
