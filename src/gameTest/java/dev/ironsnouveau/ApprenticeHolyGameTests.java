package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice_holy") @PrefixGameTestTemplate(false)
public final class ApprenticeHolyGameTests {
 @GameTest(template="empty",timeoutTicks=20) public static void registration(GameTestHelper h){ApprenticeHolyCases.registration(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void lights(GameTestHelper h){ApprenticeHolyCases.lights(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void permissions(GameTestHelper h){ApprenticeHolyCases.permissions(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void sense(GameTestHelper h){ApprenticeHolyCases.sense(h);}
 @GameTest(template="empty",timeoutTicks=25) public static void normalArrow(GameTestHelper h){ApprenticeHolyCases.normalArrow(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void chasingArrow(GameTestHelper h){ApprenticeHolyCases.chasingArrow(h);}
 @GameTest(template="empty",timeoutTicks=25) public static void failedDamage(GameTestHelper h){ApprenticeHolyCases.failedDamage(h);}
 @GameTest(template="empty",timeoutTicks=30) public static void orbit(GameTestHelper h){ApprenticeHolyCases.orbit(h);}
 @GameTest(template="empty",timeoutTicks=20) public static void speedAndSelection(GameTestHelper h){ApprenticeHolyCases.speedAndSelection(h);}
}
