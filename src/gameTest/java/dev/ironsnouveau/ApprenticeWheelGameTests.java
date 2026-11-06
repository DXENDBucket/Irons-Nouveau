package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_apprentice_wheel") @PrefixGameTestTemplate(false)
public final class ApprenticeWheelGameTests {
    @GameTest(template="empty",timeoutTicks=250)
    public static void processingLaunchAndCleanup(GameTestHelper helper) { ApprenticeMachinesGameTests.wheelProcessingLaunchAndCleanup(helper); }
}
