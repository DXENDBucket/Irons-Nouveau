package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice") @PrefixGameTestTemplate(false)
public final class ApprenticeGunGameTests {
 @GameTest(template="empty",timeoutTicks=20) public static void registration(GameTestHelper h){ApprenticeGunCases.registration(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void pointPricing(GameTestHelper h){ApprenticeGunCases.pointPricing(h);}
 @GameTest(template="empty",timeoutTicks=65) public static void quickBurst(GameTestHelper h){ApprenticeGunCases.quickBurst(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void rifleHeadshot(GameTestHelper h){ApprenticeGunCases.rifleHeadshot(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void shotgun(GameTestHelper h){ApprenticeGunCases.shotgun(h);}
 @GameTest(template="empty",timeoutTicks=40) public static void dualAlly(GameTestHelper h){ApprenticeGunCases.dualAlly(h);}
 @GameTest(template="empty",timeoutTicks=85) public static void minigunPoint(GameTestHelper h){ApprenticeGunCases.minigunPoint(h);}
 @GameTest(template="empty",timeoutTicks=95) public static void missiles(GameTestHelper h){ApprenticeGunCases.missiles(h);}
 @GameTest(template="empty",timeoutTicks=80) public static void fieldOverseer(GameTestHelper h){ApprenticeGunCases.fieldOverseer(h);}
}
