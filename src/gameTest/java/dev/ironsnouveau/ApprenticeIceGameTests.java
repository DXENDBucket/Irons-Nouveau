package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice") @PrefixGameTestTemplate(false)
public final class ApprenticeIceGameTests {
    @GameTest(template="empty",timeoutTicks=30) public static void dagger(GameTestHelper h){ApprenticeIceCases.dagger(h); }
    @GameTest(template="empty",timeoutTicks=20) public static void registration(GameTestHelper h){ApprenticeIceCases.registration(h);}
    @GameTest(template="empty",timeoutTicks=105) public static void frost(GameTestHelper h){ApprenticeIceCases.frost(h);}
    @GameTest(template="empty",timeoutTicks=145) public static void totem(GameTestHelper h){ApprenticeIceCases.totem(h);}
    @GameTest(template="empty",timeoutTicks=30) public static void fan(GameTestHelper h){ApprenticeIceCases.fan(h);}
    @GameTest(template="empty",timeoutTicks=85) public static void lunar(GameTestHelper h){ApprenticeIceCases.lunar(h);}
    @GameTest(template="empty",timeoutTicks=20) public static void pricing(GameTestHelper h){ApprenticeIceCases.pricing(h);}
    @GameTest(template="empty",timeoutTicks=45) public static void lunarOrbitBurst(GameTestHelper h){ApprenticeIceCases.lunarOrbitBurst(h);}
}
