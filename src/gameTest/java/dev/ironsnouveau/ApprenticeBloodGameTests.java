package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice") @PrefixGameTestTemplate(false)
public final class ApprenticeBloodGameTests {
    @GameTest(template="empty") public static void mist(GameTestHelper h) { ApprenticeBloodCases.mist(h); }
    @GameTest(template="empty",timeoutTicks=65) public static void higanbana(GameTestHelper h) { ApprenticeBloodCases.higanbana(h); }
    @GameTest(template="empty",timeoutTicks=50) public static void brand(GameTestHelper h) { ApprenticeBloodCases.brand(h); }
    @GameTest(template="empty") public static void registration(GameTestHelper h) { ApprenticeBloodCases.registration(h); }
    @GameTest(template="empty",timeoutTicks=50) public static void arrow(GameTestHelper h) { ApprenticeBloodCases.blade(h); }
    @GameTest(template="empty",timeoutTicks=90) public static void orbit(GameTestHelper h) { ApprenticeBloodCases.orbit(h); }
}
