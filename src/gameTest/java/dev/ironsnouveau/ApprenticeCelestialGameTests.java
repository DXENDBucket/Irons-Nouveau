package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice_celestial") @PrefixGameTestTemplate(false)
public final class ApprenticeCelestialGameTests {
    @GameTest(template="empty",timeoutTicks=180) public static void registration(GameTestHelper h){ApprenticeCelestialCases.registration(h);}
    @GameTest(template="empty",timeoutTicks=180) public static void stellarAlly(GameTestHelper h){ApprenticeCelestialCases.stellarAlly(h);}
    @GameTest(template="empty",timeoutTicks=180) public static void moonPosition(GameTestHelper h){ApprenticeCelestialCases.moonPosition(h);}
    @GameTest(template="empty",timeoutTicks=180) public static void moonCounter(GameTestHelper h){ApprenticeCelestialCases.moonCounter(h);}
    @GameTest(template="empty",timeoutTicks=180) public static void rejectionAndOwnerLoss(GameTestHelper h){ApprenticeCelestialCases.rejectionAndOwnerLoss(h);}
    @GameTest(template="empty",timeoutTicks=180) public static void stellarNoTarget(GameTestHelper h){ApprenticeCelestialCases.stellarNoTarget(h);}
}
