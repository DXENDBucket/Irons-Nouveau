package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import jp.aquafactory.apprenticecodex.spell.tinylumberjack.TinyLumberjackSawEntity;
import jp.aquafactory.apprenticecodex.spell.worldflatter.WorldFlatterDrillEntity;
import jp.aquafactory.apprenticecodex.spell.grindrunner.GrindRunnerWheelEntity;
import dev.ironsnouveau.compat.apprentice.NativeMachineState;

@GameTestHolder("irons_nouveau_apprentice_machines") @PrefixGameTestTemplate(false)
public final class ApprenticeMachinesGameTests {
    @GameTest(template="empty") public static void recipesAndUnloadedGroundRejection(GameTestHelper h) {
        for(var id:java.util.List.of("tiny_lumberjack","world_flatter","grind_runner")) {
            var glyph=part(id);
            h.assertTrue(glyph!=null&&h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Real scroll recipe: "+id);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints: "+id);
        }
        var caster=cow(h,1,1);var balance=new AtomicInteger(10000);
        var pos=new BlockPos(200000,200,200000);
        apply(h,caster,"grind_runner",new BlockHitResult(pos.getCenter(),Direction.UP,pos,false),balance);
        h.assertTrue(balance.get()==10000,"Unloaded ground probe is rejected without payment");h.succeed();
    }

    @GameTest(template="empty") public static void sawCombatUpkeepAndAllyPose(GameTestHelper h) {
        var caster=cow(h,1,1);var actor=cow(h,5,5);var enemy=cow(h,5,7);tough(enemy);ally(h,caster,actor);
        actor.setYRot(90);actor.setYHeadRot(0);actor.setXRot(0);
        var balance=new AtomicInteger(10000);apply(h,caster,"tiny_lumberjack",new EntityHitResult(actor),balance);
        var weapons=h.getLevel().getEntitiesOfClass(TinyLumberjackSawEntity.class,actor.getBoundingBox().inflate(4));
        h.assertTrue(weapons.size()==1&&weapons.get(0).getOwner()==actor,"Ally owns the native execution geometry");var saw=weapons.get(0);int paid=balance.get();
        h.runAfterDelay(24,()->{
            h.assertTrue(enemy.getHealth()<200&&actor.getHealth()==actor.getMaxHealth(),"Native saw attacks without harming ally executor");
            var binding=((NativeMachineState)saw).ironsNouveau$machine();
            h.assertTrue(Math.abs(net.minecraft.util.Mth.wrapDegrees(saw.getYRot()-binding.yaw()))<.1,"Saw uses executor head direction");
            h.assertTrue(balance.get()<paid,"Original payer funds the continuous native attacks");balance.set(0);
        });
        h.runAfterDelay(38,()->{h.assertTrue(saw.isRemoved(),"Unfunded saw stops before more native attacks");h.succeed();});
    }

    @GameTest(template="empty") public static void drillCombatAndNativeArmorDebuff(GameTestHelper h) {
        var caster=cow(h,1,1);var enemy=cow(h,6,6);tough(enemy);var balance=new AtomicInteger(10000);
        apply(h,caster,"world_flatter",new EntityHitResult(enemy),balance);
        h.runAfterDelay(24,()->{
            h.assertTrue(enemy.getHealth()<200&&enemy.getActiveEffects().stream().anyMatch(e->e.getDescriptionId().contains("penetrated_armor")),"Native drill attacks and applies armor penetration");
            caster.setHealth(0);
        });
        h.runAfterDelay(29,()->{h.assertTrue(h.getLevel().getEntitiesOfClass(WorldFlatterDrillEntity.class,enemy.getBoundingBox().inflate(4)).isEmpty(),"Drill ends on payer death");h.succeed();});
    }

    @GameTest(template="empty") public static void sawNativeConnectedTree(GameTestHelper h) {
        var player=HolyTestPlatform.player(h,new AtomicInteger());h.getLevel().addNewPlayer(player);player.setNoGravity(true);
        var root=h.absolutePos(new BlockPos(6,3,5));
        for(int y=0;y<3;++y)h.getLevel().setBlockAndUpdate(root.above(y),Blocks.OAK_LOG.defaultBlockState());
        var balance=new AtomicInteger(10000);
        apply(h,player,"tiny_lumberjack",new BlockHitResult(root.getCenter().add(0,0,-.5),Direction.NORTH,root,false),balance);
        h.runAfterDelay(55,()->{
            for(int y=0;y<3;++y)h.assertTrue(h.getLevel().getBlockState(root.above(y)).isAir(),"Native tree job cuts connected log "+y);
            h.assertTrue(balance.get()<10000,"Native tree work runs on billed channel");player.discard();h.succeed();
        });
    }

    @GameTest(template="empty") public static void drillNativeMiningPlane(GameTestHelper h) {
        var player=HolyTestPlatform.player(h,new AtomicInteger());h.getLevel().addNewPlayer(player);player.setNoGravity(true);
        var center=h.absolutePos(new BlockPos(6,2,6));
        for(int x=-1;x<=1;++x)for(int z=-1;z<=1;++z)h.getLevel().setBlockAndUpdate(center.offset(x,0,z),Blocks.STONE.defaultBlockState());
        var balance=new AtomicInteger(10000);
        apply(h,player,"world_flatter",new BlockHitResult(center.getCenter().add(0,.5,0),Direction.UP,center,false),balance);
        h.runAfterDelay(45,()->{
            for(int x=-1;x<=1;++x)for(int z=-1;z<=1;++z)h.assertTrue(h.getLevel().getBlockState(center.offset(x,0,z)).isAir(),"Native 3x3 mining plane");
            player.discard();h.succeed();
        });
    }

    public static void wheelProcessingLaunchAndCleanup(GameTestHelper h) {
        var caster=cow(h,1,1);caster.setYRot(-90);caster.setYHeadRot(-90);
        var center=h.absolutePos(new BlockPos(6,2,6));
        for(int x=-1;x<=45;++x)for(int z=-1;z<=1;++z)h.getLevel().setBlockAndUpdate(center.offset(x,0,z),Blocks.STONE.defaultBlockState());
        var item=new ItemEntity(h.getLevel(),center.getX()+.5,center.getY()+1.1,center.getZ()+.5,new ItemStack(Items.BONE,4));item.setNoGravity(true);item.setDeltaMovement(Vec3.ZERO);h.getLevel().addFreshEntity(item);
        var balance=new AtomicInteger(10000);apply(h,caster,"grind_runner",new BlockHitResult(center.getCenter().add(0,.5,0),Direction.UP,center,false),balance);
        var list=h.getLevel().getEntitiesOfClass(GrindRunnerWheelEntity.class,new AABB(center).inflate(6));h.assertTrue(list.size()==1,"Native dropping wheel exists");var wheel=list.get(0);int first=balance.get();
        h.runAfterDelay(22,()->{
            int output=h.getLevel().getEntitiesOfClass(ItemEntity.class,new AABB(center).inflate(3)).stream().filter(e->e.getItem().is(Items.BONE_MEAL)).mapToInt(e->e.getItem().getCount()).sum();
            h.assertTrue(output==24&&!item.getItem().is(Items.BONE),"Native grinding: output="+output+", source="+item.getItem()+", removed="+item.isRemoved()+", wheel="+wheel.position()+", itemPos="+item.position());
            h.assertTrue(balance.get()<first,"Grinding pays continuous upkeep");
        });
        h.runAfterDelay(111,()->h.assertTrue(wheel.getX()>center.getX()+2,"Normal completion releases the native wheel forward"));
        h.runAfterDelay(170,()->{h.assertTrue(wheel.isRemoved(),"Rolling and stopping finish natively");h.succeed();});
    }
}
