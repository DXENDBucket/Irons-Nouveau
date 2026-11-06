package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.arsconflux.api.context.CastContext;
import dev.arsconflux.api.resource.ResourceAccount;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.glyph.*;
import dev.ironsnouveau.mixin.*;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import jp.aquafactory.apprenticecodex.spell.echoarrow.*;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;

@GameTestHolder("irons_nouveau_apprentice_eldritch") @PrefixGameTestTemplate(false)
public final class ApprenticeEldritchGameTests {
    private static ResourceAccount account(AtomicInteger balance) {
        return new ResourceAccount() {
            public Object reservationKey() { return balance; }
            public boolean canSpend(int n) { return balance.get() >= n; }
            public void spend(int n) { balance.addAndGet(-n); }
        };
    }
    private static CastSession launch(GameTestHelper h, LivingEntity caster, AtomicInteger mana, AtomicInteger hits) {
        var spell = SpellRegistry.getSpell(Locations.id("apprenticecodex:echo_arrow"));
        var resource = account(mana);
        var plan = new CastPlan(part("echo_arrow").getRegistryName(), spell.getSpellResource(), 1,
                spell.getSpellPower(1, caster), new CastModifiers(0, 1), 450);
        var session = new CastSession(h.getLevel(), CastContext.detached(caster, null, resource), plan,
                AimSource.fixed(new CastAim(caster.getEyePosition(), new Vec3(1, 0, 0), null)),
                new EchoArrowExecution(h.getLevel()), hit -> hits.incrementAndGet()).billing(new TriggerMana(caster, null, resource), false);
        h.assertTrue(CastSessions.start(session), "Complete native volley starts");
        return session;
    }
    private static EchoArrowEntity initial(GameTestHelper h, LivingEntity caster) {
        return h.getLevel().getEntitiesOfClass(EchoArrowEntity.class, caster.getBoundingBox().inflate(3), EchoArrowEntity::isInitial).get(0);
    }
    @GameTest(template = "empty") public static void registrationRecipesAndAugments(GameTestHelper h) {
        for (var name : java.util.List.of("deep_sensor", "spectral_wing", "echo_arrow")) {
            var glyph = part(name);
            h.assertTrue(glyph != null && h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(), "Real recipe: " + name);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(), "AI hints: " + name);
        }
        var adapter = ((NativeFormAugment) part("echo_arrow")).adapter();
        h.assertTrue(adapter.maxTicks(SpellRegistry.getSpell(Locations.id("apprenticecodex:echo_arrow")), 1, cow(h, 1, 1), 60) >= 425,
                "Incoming carrier expiry leaves time for the native delayed volley");
        h.succeed();
    }
    @GameTest(template = "empty") public static void sensorPlayerRecipientAndFreeInvalidTargets(GameTestHelper h) {
        var caster = cow(h, 1, 1); var player = ScrollProgressGameTests.player(h);
        ally(h, caster, player);
        // Player scoreboard membership uses its name, unlike a mob's UUID.
        h.getLevel().getScoreboard().addPlayerToTeam(player.getScoreboardName(), caster.getTeam());
        h.assertTrue(dev.arsconflux.api.targeting.Allies.areAllies(caster, player), "Fixture has a real allied player");
        var mana = new AtomicInteger(10000);
        apply(h, caster, "deep_sensor", new EntityHitResult(player), mana);
        var effect = player.getEffect(EffectRegistry.SENSE_SENSOR);
        int nativeTicks = ((ApprenticeDeepSensorAccess) SpellRegistry.getSpell(Locations.id("apprenticecodex:deep_sensor"))).ironsNouveau$duration(1, caster);
        h.assertTrue(effect != null && effect.getDuration() == nativeTicks && mana.get() < 10000, "Native sense status on ally uses payer strength");
        int paid = mana.get(); apply(h, caster, "deep_sensor", new EntityHitResult(caster), mana);
        h.assertTrue(mana.get() == paid, "Non-player recipient is not charged for a non-functional sensor");
        h.succeed();
    }
    @GameTest(template = "empty") public static void wingsLaunchBoostConflictAndCleanup(GameTestHelper h) {
        ServerPlayer player = ScrollProgressGameTests.player(h); player.setYRot(-90); player.setYHeadRot(-90);
        var mana = new AtomicInteger(10000);
        apply(h, player, "spectral_wing", new EntityHitResult(player), mana);
        var state = Capabilities.getSpellDataOrNull(player).get(CodexSpellStateTypeRegister.SPECTRAL_WING_STATE);
        h.assertTrue(state.active && state.startedBySpell && player.getDeltaMovement().y >= 1.05, "Native launch state and impulse");
        apply(h, player, "spectral_wing", new EntityHitResult(player), mana);
        h.assertTrue(player.getDeltaMovement().x > 2.5 && player.isAutoSpinAttack(), "Native airborne boost and spin");
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(Items.ELYTRA)); int paid = mana.get();
        apply(h, player, "spectral_wing", new EntityHitResult(player), mana);
        h.assertTrue(mana.get() == paid, "Conflicting wings fail without charge");
        player.removeEffect(EffectRegistry.SPECTRAL_WING);
        h.assertTrue(!state.active, "Native removal resets flight state"); h.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 55) public static void nativeVolleyContinuesAfterInitialArrowEnds(GameTestHelper h) {
        var caster = cow(h, 1, 1); var target = cow(h, 7, 1); tough(target);
        var mana = new AtomicInteger(10000); var hits = new AtomicInteger(); var session = launch(h, caster, mana, hits);
        var arrow = initial(h, caster);
        var core = h.getLevel().getEntitiesOfClass(EchoArrowCoreEntity.class, caster.getBoundingBox().inflate(3)).get(0);
        ((EchoArrowState) (Object) arrow).ironsNouveau$hit(new EntityHitResult(target, target.getEyePosition()));
        h.assertTrue(arrow.isRemoved() && !core.isRemoved() && hits.get() == 1, "Successful native first hit starts delayed core and continues effects");
        int paid = mana.get(); int count = core.totalCount();
        h.runAfterDelay(13, () -> {
            h.assertTrue(session.active() && count == ((ApprenticeEchoArrowAccess) SpellRegistry.getSpell(Locations.id("apprenticecodex:echo_arrow"))).ironsNouveau$count(1, caster), "Session survives the first arrow with native count");
            var arrows = h.getLevel().getEntitiesOfClass(EchoArrowEntity.class, caster.getBoundingBox().inflate(12), a -> !a.isInitial());
            h.assertTrue(!arrows.isEmpty() && arrows.stream().allMatch(a -> ((EchoArrowState) (Object) a).ironsNouveau$session() == session
                    && dev.arsconflux.api.damage.NativeSpellDamage.context(a).caster() == caster), "Delayed arrows inherit continuation and damage context");
            h.assertTrue(mana.get() == paid, "Follow-ups do not repay the full native volley cost");
            session.finish(CastSession.EndReason.COMPLETED); h.succeed();
        });
    }
    @GameTest(template = "empty") public static void rejectedDamageDoesNotContinueAndCancellationCleansCore(GameTestHelper h) {
        var caster = cow(h, 1, 1); var target = cow(h, 7, 1); tough(target); target.setInvulnerable(true);
        var hits = new AtomicInteger(); var session = launch(h, caster, new AtomicInteger(10000), hits);
        ((EchoArrowState) (Object) initial(h, caster)).ironsNouveau$hit(new EntityHitResult(target));
        h.assertTrue(hits.get() == 0 && target.getHealth() == 200, "Canceled damage does not authorize effects");
        session.finish(CastSession.EndReason.DENIED);
        h.assertTrue(h.getLevel().getEntitiesOfClass(EchoArrowCoreEntity.class, caster.getBoundingBox().inflate(3)).isEmpty(), "Cancelled volley leaves no active core"); h.succeed();
    }
    @GameTest(template = "empty", timeoutTicks = 45) public static void orbitUsesOneDriverAndRetainsNativeDelayedCore(GameTestHelper h) {
        var caster = cow(h, 5, 5); var mana = new AtomicInteger(10000);
        var spell = new Spell(MethodSelf.INSTANCE, com.hollingsworth.arsnouveau.common.spell.effect.EffectOrbit.INSTANCE, part("echo_arrow"));
        new SpellResolver(context(h, caster, spell, mana)).onCast(ItemStack.EMPTY, h.getLevel());
        var arrows = h.getLevel().getEntitiesOfClass(EchoArrowEntity.class, caster.getBoundingBox().inflate(8), EchoArrowEntity::isInitial);
        h.assertTrue(!arrows.isEmpty(), "Orbit has native echo visuals");
        h.runAfterDelay(8, () -> {
            var arrow = arrows.get(0); var state = (EchoArrowState) (Object) arrow;
            h.assertTrue(state.ironsNouveau$arsDriven() && !arrow.isRemoved() && state.confluxTrajectory().position().distanceTo(arrow.position()) < .01,
                    "Orbit motion and native visual remain aligned");
            var pos = h.absolutePos(new BlockPos(7, 1, 7));
            state.ironsNouveau$session().activate(() -> { state.ironsNouveau$hit(new BlockHitResult(pos.getCenter(), Direction.UP, pos, false)); return true; });
            h.runAfterDelay(13, () -> {
                var children = h.getLevel().getEntitiesOfClass(EchoArrowEntity.class, caster.getBoundingBox().inflate(16), a -> !a.isInitial());
                h.assertTrue(!children.isEmpty(), "Ars-driven initial impact still produces the native delayed volley");
                for (var initial : arrows) ((EchoArrowState) (Object) initial).ironsNouveau$session().finish(CastSession.EndReason.COMPLETED);
                h.succeed();
            });
        });
    }
}
