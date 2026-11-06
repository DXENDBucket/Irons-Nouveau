package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("irons_nouveau_apprentice_nature_tools") @PrefixGameTestTemplate(false)
public final class ApprenticeNatureToolsGameTests {
    @GameTest(template="empty") public static void recipesAndPlayerBoundaries(GameTestHelper h) {
        var mob = cow(h, 1, 1); var balance = new AtomicInteger(10000);
        for (var id : java.util.List.of("earth_forge", "harvest_moon", "treasure_divination")) {
            var glyph = part(id);
            h.assertTrue(glyph != null && h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(), "Real scroll recipe: " + id);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(), "AI hints: " + id);
            apply(h, mob, id, new EntityHitResult(mob), balance);
        }
        h.assertTrue(balance.get() == 10000, "Player-only native work does not charge mobs"); h.succeed();
    }

    @GameTest(template="empty") public static void dirtPlaneAndCancelledOwner(GameTestHelper h) {
        var world = h.getLevel(); var player = HolyTestPlatform.player(h, new AtomicInteger());
        var base = h.absolutePos(new BlockPos(6, 2, 6));
        world.setBlockAndUpdate(base, Blocks.STONE.defaultBlockState());
        for (int x=-1; x<=1; ++x) for (int z=-1; z<=1; ++z) world.setBlockAndUpdate(base.offset(x, 1, z), Blocks.AIR.defaultBlockState());
        var balance = new AtomicInteger(10000);
        apply(h, player, "earth_forge", new BlockHitResult(base.getCenter().add(0,.5,0), Direction.UP, base, false), balance);
        h.assertTrue(balance.get() < 10000 && world.getBlockState(base.above()).isAir(), "Placement is queued and paid, not instant");
        h.runAfterDelay(4, () -> {
            h.assertTrue(world.getBlockState(base.above()).is(Blocks.DIRT), "Native job places the center first");
            player.setHealth(0);
        });
        h.runAfterDelay(28, () -> {
            int placed=0;
            for (int x=-1; x<=1; ++x) for (int z=-1; z<=1; ++z) if(world.getBlockState(base.offset(x,1,z)).is(Blocks.DIRT)) ++placed;
            h.assertTrue(placed>0 && placed<9, "Owner loss stops the remaining native work"); h.succeed();
        });
    }

    @GameTest(template="empty") public static void harvestMaturityAndEmptyField(GameTestHelper h) {
        var world = h.getLevel(); var player = HolyTestPlatform.player(h, new AtomicInteger());
        var ripe = player.blockPosition().offset(2,0,0); var young = ripe.offset(1,0,0);
        for (var p : java.util.List.of(ripe, young)) world.setBlockAndUpdate(p.below(), Blocks.FARMLAND.defaultBlockState());
        world.setBlockAndUpdate(ripe, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE,7));
        world.setBlockAndUpdate(young, Blocks.WHEAT.defaultBlockState().setValue(CropBlock.AGE,1));
        var balance = new AtomicInteger(10000); apply(h, player, "harvest_moon", new EntityHitResult(player), balance);
        h.assertTrue(balance.get()<10000, "A real harvest task is paid"); int paid = balance.get();
        h.runAfterDelay(6, () -> {
            h.assertTrue(world.getBlockState(ripe).is(Blocks.WHEAT) && world.getBlockState(ripe).getValue(CropBlock.AGE)<7, "Native harvest keeps a renewable crop");
            h.assertTrue(world.getBlockState(young).getValue(CropBlock.AGE)==1, "Unripe crops are untouched");
            apply(h, player, "harvest_moon", new EntityHitResult(player), balance);
            h.assertTrue(balance.get()==paid, "Empty harvest produces no bill"); h.succeed();
        });
    }

    @GameTest(template="empty") public static void treasureUpkeepAndNativeNoiseCancellation(GameTestHelper h) {
        var packets = new AtomicInteger(); var player = HolyTestPlatform.player(h, packets);
        var balance = new AtomicInteger(10000); apply(h, player, "treasure_divination", new EntityHitResult(player), balance); int first = balance.get();
        h.runAfterDelay(23, () -> {
            h.assertTrue(packets.get()>0 && balance.get()<first, "Native distance messages and shared upkeep are active");
            var origin=player.blockPosition();
            for(int x=-2;x<=2;++x) for(int z=-2;z<=2;++z) for(int y=0;y<3;++y) h.getLevel().setBlockAndUpdate(origin.offset(x,y,z),Blocks.ANCIENT_DEBRIS.defaultBlockState());
        });
        var stopped = new AtomicInteger();
        h.runAfterDelay(43, () -> stopped.set(balance.get()));
        h.runAfterDelay(65, () -> {
            h.assertTrue(balance.get()==stopped.get(), "Native >64-target noise ends this Conflux channel and its upkeep"); h.succeed();
        });
    }
}
