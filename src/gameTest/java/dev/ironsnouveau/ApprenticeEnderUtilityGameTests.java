package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import dev.ironsnouveau.compat.apprentice.AutoMagnetBilling;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.automagnet.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Compiled only in this batch; run with Apprentice Codex when memory permits. */
@GameTestHolder("irons_nouveau_apprentice_ender_utility")
@PrefixGameTestTemplate(false)
public final class ApprenticeEnderUtilityGameTests {
    @GameTest(template="empty") public static void playerOnlyFailureIsFree(GameTestHelper h) {
        var mob = cow(h, 2, 2);
        for (String id : java.util.List.of("remote_eye", "auto_magnet")) {
            var mana = new AtomicInteger(10000);
            apply(h, mob, id, new EntityHitResult(mob), mana);
            h.assertTrue(mana.get() == 10000, "Unsupported NPC recipient must not pay: " + id);
        }
        h.succeed();
    }

    @GameTest(template="empty") public static void remoteEyeKeepsNativeStateAndSync(GameTestHelper h) {
        var packets = new AtomicInteger();
        var player = HolyTestPlatform.player(h, packets);
        var mana = new AtomicInteger(10000);
        apply(h, player, "remote_eye", new EntityHitResult(player), mana);
        var state = Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.REMOTE_EYE_STATE);
        h.assertTrue(state.activeDurationTicks > 0 && state.activeUntilGameTime > h.getLevel().getGameTime(), "Native camera state active");
        h.assertTrue(state.anchorX == player.getX() && state.anchorY == player.getY() && state.anchorZ == player.getZ(), "Camera body anchor belongs to recipient");
        h.assertTrue(packets.get() > 0 && mana.get() < 10000, "Camera sync and startup payment");
        h.succeed();
    }

    @GameTest(template="empty") public static void manifestNativeBookAtPosition(GameTestHelper h) {
        var caster = cow(h, 1, 1);
        var pos = h.absoluteVec(new Vec3(5, 4, 5));
        var mana = new AtomicInteger(10000);
        apply(h, caster, "manifestation_grimoire", new BlockHitResult(pos, net.minecraft.core.Direction.UP,
                net.minecraft.core.BlockPos.containing(pos), false), mana);
        var items = h.getLevel().getEntitiesOfClass(ItemEntity.class, new AABB(pos, pos).inflate(1));
        h.assertTrue(items.size() == 1 && items.get(0).getItem().is(jp.aquafactory.apprenticecodex.registry.ItemRegistry.ENDER_GRIMOIRE.get()), "Original grimoire item created");
        h.assertTrue(items.get(0).isNoGravity() && items.get(0).getDeltaMovement().lengthSqr() == 0 && mana.get() < 10000, "Native stationary drop and startup payment");
        h.succeed();
    }

    @GameTest(template="empty") public static void magnetPaysOriginalAccountAndNativeToggleClearsIt(GameTestHelper h) throws Exception {
        var payer = cow(h, 1, 1);
        var player = HolyTestPlatform.player(h, new AtomicInteger());
        h.getLevel().addNewPlayer(player);
        ally(h, payer, player);
        var mana = new AtomicInteger(10000);
        apply(h, payer, "auto_magnet", new EntityHitResult(player), mana);
        var state = Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.AUTO_MAGNET_STATE);
        var familiar = (AutoMagnetFamiliarEntity) h.getLevel().getEntity(state.getFamiliarUuid());
        h.assertTrue(familiar != null && AutoMagnetBilling.managed(player), "Native familiar bound to Ars account");
        var method = AutoMagnetFamiliarEntity.class.getDeclaredMethod("tryConsumeCollectMana", net.minecraft.world.entity.LivingEntity.class);
        method.setAccessible(true);
        int paid = mana.get();
        h.assertTrue((boolean) method.invoke(familiar, player) && mana.get() < paid, "Actual native transfer entry charges original payer account");
        mana.set(0);
        h.assertTrue(!(boolean) method.invoke(familiar, player), "Empty payer account stops paid item transfer");
        AutoMagnetFamiliarManager.activate(player, 8, 10, AutoMagnetCollectionMode.NORMAL);
        h.assertTrue(!AutoMagnetBilling.managed(player), "Native activation restores native resource rules");
        AutoMagnetFamiliarManager.deactivate(player);
        player.discard();
        h.succeed();
    }
}
