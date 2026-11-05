package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice_channels") @PrefixGameTestTemplate(false)
public final class ApprenticeHolyChannelGameTests {
 @GameTest(template="empty",timeoutTicks=20) public static void registration(GameTestHelper h){ApprenticeHolyChannelCases.registration(h);}
 @GameTest(template="empty",timeoutTicks=40) public static void mendingAllySwap(GameTestHelper h){ApprenticeHolyChannelCases.mendingAllySwap(h);}
 @GameTest(template="empty",timeoutTicks=40) public static void mendingCompletionAndIsolation(GameTestHelper h){ApprenticeHolyChannelCases.mendingCompletionAndIsolation(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void rejection(GameTestHelper h){ApprenticeHolyChannelCases.rejection(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void arsCharge(GameTestHelper h){ApprenticeHolyChannelCases.arsCharge(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void ironCharge(GameTestHelper h){ApprenticeHolyChannelCases.ironCharge(h);}
 @GameTest(template="empty",timeoutTicks=85) public static void rayFullAndMana(GameTestHelper h){ApprenticeHolyChannelCases.rayFullAndMana(h);}
 @GameTest(template="empty",timeoutTicks=40) public static void rayAllyHeading(GameTestHelper h){ApprenticeHolyChannelCases.rayAllyHeading(h);}
 @GameTest(template="empty",timeoutTicks=60) public static void rayPosition(GameTestHelper h){ApprenticeHolyChannelCases.rayPosition(h);}
}
