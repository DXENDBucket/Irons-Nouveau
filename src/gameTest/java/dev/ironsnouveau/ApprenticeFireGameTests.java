package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice") @PrefixGameTestTemplate(false)
public final class ApprenticeFireGameTests {
 @GameTest(template="empty",timeoutTicks=20) public static void registration(GameTestHelper h){ApprenticeFireCases.registration(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void catchFlame(GameTestHelper h){ApprenticeFireCases.catchFlame(h);}
 @GameTest(template="empty",timeoutTicks=25) public static void jet(GameTestHelper h){ApprenticeFireCases.jet(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void smash(GameTestHelper h){ApprenticeFireCases.smash(h);}
 @GameTest(template="empty",timeoutTicks=50) public static void processPoint(GameTestHelper h){ApprenticeFireCases.processPoint(h);}
 @GameTest(template="empty",timeoutTicks=25) public static void processAlly(GameTestHelper h){ApprenticeFireCases.processAlly(h);}
 @GameTest(template="empty",timeoutTicks=25) public static void slice(GameTestHelper h){ApprenticeFireCases.slice(h);}
 @GameTest(template="empty",timeoutTicks=35) public static void spearBurst(GameTestHelper h){ApprenticeFireCases.spearBurst(h);}
 @GameTest(template="empty",timeoutTicks=35) public static void shellBurst(GameTestHelper h){ApprenticeFireCases.shellBurst(h);}
}
