package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice") @PrefixGameTestTemplate(false)
public final class ApprenticeLightningGameTests {
 @GameTest(template="empty",timeoutTicks=30) public static void arrowTrajectoryWall(GameTestHelper h){ApprenticeLightningCases.arrowTrajectoryWall(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void registration(GameTestHelper h){ApprenticeLightningCases.registration(h);}
 @GameTest(template="empty",timeoutTicks=25) public static void shock(GameTestHelper h){ApprenticeLightningCases.shock(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void shiden(GameTestHelper h){ApprenticeLightningCases.shiden(h);}
 @GameTest(template="empty",timeoutTicks=35) public static void skyVolley(GameTestHelper h){ApprenticeLightningCases.skyVolley(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void pricing(GameTestHelper h){ApprenticeLightningCases.pricing(h);}
 @GameTest(template="empty",timeoutTicks=35) public static void arrowPiercing(GameTestHelper h){ApprenticeLightningCases.arrowPiercing(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void arrowFailedDamage(GameTestHelper h){ApprenticeLightningCases.arrowFailedDamage(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void arrowOrbit(GameTestHelper h){ApprenticeLightningCases.arrowOrbit(h);}
 @GameTest(template="empty",timeoutTicks=25) public static void skySingle(GameTestHelper h){ApprenticeLightningCases.skySingle(h);}
}
