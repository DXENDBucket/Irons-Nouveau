package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.projectile.Snowball;
import net.neoforged.neoforge.gametest.*;
/** No optional-native class appears in this test's descriptors or body. */
@GameTestHolder("irons_nouveau_alchemy_absence") @PrefixGameTestTemplate(false)
public final class AlchemyAbsenceGameTests {
    @GameTest(template="empty") public static void optionalAbsentAndVanillaThrowablesStillWork(GameTestHelper h) {
        var id=dev.ironsnouveau.platform.Locations.id("irons_nouveau:glyph_native/apprenticecodex/compound_phial");
        h.assertTrue(com.hollingsworth.arsnouveau.api.registry.GlyphRegistry.getSpellPart(id)==null,"No Apprentice Codex glyph is registered when absent");
        var snowball=new Snowball(h.getLevel(),0,0,0);snowball.setPos(h.absoluteVec(new net.minecraft.world.phys.Vec3(4,5,4)));snowball.setDeltaMovement(.2,0,0);h.getLevel().addFreshEntity(snowball);var start=snowball.getX();
        h.runAfterDelay(2,()->{h.assertTrue(snowball.getX()>start&&snowball.getDeltaMovement().y<0,"Unmanaged vanilla throwing physics remain active");h.succeed();});
    }
}
