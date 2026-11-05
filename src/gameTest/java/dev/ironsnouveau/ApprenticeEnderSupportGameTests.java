package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Compiled regression cases; execution is deferred until the test instance has enough memory. */
@GameTestHolder("irons_nouveau_apprentice_ender_support")
@PrefixGameTestTemplate(false)
public final class ApprenticeEnderSupportGameTests {
    @GameTest(template="empty") public static void shelfExportsIntoClickedNeighbour(GameTestHelper h) {
        var player = HolyTestPlatform.player(h, new AtomicInteger());
        player.setShiftKeyDown(true);
        var clicked = h.absolutePos(new net.minecraft.core.BlockPos(3, 2, 3));
        var world = h.getLevel();
        world.setBlockAndUpdate(clicked, net.minecraft.world.level.block.Blocks.CHEST.defaultBlockState());
        var mana = new AtomicInteger(10000);
        apply(h, player, "personal_shelf", new net.minecraft.world.phys.BlockHitResult(
                clicked.getCenter(), net.minecraft.core.Direction.UP, clicked, false), mana);
        var shelf = world.getBlockEntity(clicked.above());
        h.assertTrue(shelf instanceof jp.aquafactory.apprenticecodex.spell.personalshelf.PersonalShelfChestBlockEntity,
                "Native shelf created adjacent to the selected container");
        var tag = shelf.saveWithFullMetadata(world.registryAccess());
        h.assertTrue(tag.getBoolean("IsExportMode") && tag.getInt("ExportFacing") == net.minecraft.core.Direction.DOWN.get3DDataValue(),
                "Native export faces back into the clicked container");
        h.assertTrue(mana.get() < 10000, "Successful placement charged");
        h.succeed();
    }

    @GameTest(template="empty") public static void rejectsNonPlayersWithoutPayment(GameTestHelper h) {
        var mob = cow(h, 2, 2);
        for (String spell : java.util.List.of("assist_wings", "mirage_avoidance", "long_stride", "personal_shelf")) {
            var mana = new AtomicInteger(10000);
            apply(h, mob, spell, new EntityHitResult(mob), mana);
            h.assertTrue(mana.get() == 10000, spell + " rejects unsupported actor without payment");
        }
        h.succeed();
    }

    @GameTest(template="empty") public static void wingsKeepAirJumpLimit(GameTestHelper h) {
        var player = HolyTestPlatform.player(h, new AtomicInteger());
        var mana = new AtomicInteger(10000);
        player.setOnGround(false);
        apply(h, player, "assist_wings", new EntityHitResult(player), mana);
        apply(h, player, "assist_wings", new EntityHitResult(player), mana);
        int paid = mana.get();
        apply(h, player, "assist_wings", new EntityHitResult(player), mana);
        h.assertTrue(Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.ASSIST_WINGS_STATE).doneJump == 2,
                "Native level-one airborne jump count remains two");
        h.assertTrue(paid < 10000 && mana.get() == paid, "Exhausted jump is not charged");
        h.succeed();
    }

    @GameTest(template="empty") public static void evasionKeepsNativeStateAndRejectsRestart(GameTestHelper h) {
        var player = HolyTestPlatform.player(h, new AtomicInteger());
        var mana = new AtomicInteger(10000);
        apply(h, player, "mirage_avoidance", new EntityHitResult(player), mana);
        int paid = mana.get();
        var state = Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.MIRAGE_AVOIDANCE_STATE);
        h.assertTrue(state.activeUntilGameTime > h.getLevel().getGameTime(), "Native evasion started");
        h.assertTrue(state.invulnerableUntilGameTime < state.activeUntilGameTime, "Recovery is not invulnerable");
        apply(h, player, "mirage_avoidance", new EntityHitResult(player), mana);
        h.assertTrue(paid < 10000 && mana.get() == paid, "Active evasion cannot restart or charge again");
        h.succeed();
    }

    @GameTest(template="empty", timeoutTicks=40) public static void strideUpkeepAndDeduplication(GameTestHelper h) {
        var player = HolyTestPlatform.player(h, new AtomicInteger());
        var mana = new AtomicInteger(10000);
        apply(h, player, "long_stride", new EntityHitResult(player), mana);
        int paid = mana.get();
        h.assertTrue(player.hasEffect(EffectRegistry.LONG_STRIDE_MOBILITY), "Native mobility applied");
        apply(h, player, "long_stride", new EntityHitResult(player), mana);
        h.assertTrue(mana.get() == paid, "Duplicate channel rejected before payment");
        h.runAfterDelay(12, () -> {
            h.assertTrue(mana.get() < paid, "Channel pays upkeep from original account");
            mana.set(0);
        });
        h.runAfterDelay(23, () -> {
            h.assertTrue(!dev.ironsnouveau.casting.CastSessions.isCasting(player) && mana.get() == 0,
                    "Empty account closes the mobility channel");
            h.succeed();
        });
    }
}
