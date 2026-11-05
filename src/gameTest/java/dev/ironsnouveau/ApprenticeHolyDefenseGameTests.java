package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice_defense") @PrefixGameTestTemplate(false)
public final class ApprenticeHolyDefenseGameTests {
    @GameTest(template="empty",timeoutTicks=45) public static void registration(GameTestHelper h) { ApprenticeHolyDefenseCases.registration(h); }
    @GameTest(template="empty",timeoutTicks=45) public static void forceAllyPayment(GameTestHelper h) { ApprenticeHolyDefenseCases.forceAllyPayment(h); }
    @GameTest(template="empty",timeoutTicks=45) public static void forceProjectileExhaustion(GameTestHelper h) { ApprenticeHolyDefenseCases.forceProjectileExhaustion(h); }
    @GameTest(template="empty",timeoutTicks=45) public static void mysticHeadAndCounter(GameTestHelper h) { ApprenticeHolyDefenseCases.mysticHeadAndCounter(h); }
    @GameTest(template="empty",timeoutTicks=45) public static void mysticCounterspell(GameTestHelper h) { ApprenticeHolyDefenseCases.mysticCounterspell(h); }
    @GameTest(template="empty",timeoutTicks=45) public static void rejection(GameTestHelper h) { ApprenticeHolyDefenseCases.rejection(h); }
    @GameTest(template="empty",timeoutTicks=45) public static void phalanxNpcThrust(GameTestHelper h) { ApprenticeHolyDefenseCases.phalanxNpcThrust(h); }
    @GameTest(template="empty",timeoutTicks=45) public static void nativeCastIsolation(GameTestHelper h) { ApprenticeHolyDefenseCases.nativeCastIsolation(h); }
    @GameTest(template="empty",timeoutTicks=45) public static void lostOwnerCleanup(GameTestHelper h) { ApprenticeHolyDefenseCases.lostOwnerCleanup(h); }
}
