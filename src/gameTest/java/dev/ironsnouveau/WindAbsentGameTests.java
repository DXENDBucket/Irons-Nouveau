package dev.ironsnouveau;
import net.minecraft.gametest.framework.*;
import net.neoforged.neoforge.gametest.*;
@GameTestHolder("irons_nouveau_wind_absent") @PrefixGameTestTemplate(false)
public final class WindAbsentGameTests {
    @GameTest(template="empty") public static void optional(GameTestHelper h){
        for(var name:dev.ironsnouveau.compat.wind.WindManualCatalog.SPELLS)
            h.assertTrue(com.hollingsworth.arsnouveau.api.registry.GlyphRegistry.getSpellPart(
                    dev.ironsnouveau.compat.NativeSpellIndex.glyphId(dev.ironsnouveau.platform.Locations.id("wind_spellbooks",name)))==null,
                    "Absent optional mod registers no orphan glyph: "+name);
        if(!net.minecraft.core.registries.BuiltInRegistries.MOB_EFFECT.containsKey(dev.ironsnouveau.platform.Locations.id("apprenticecodex","mist_form"))) {
            var cow=net.minecraft.world.entity.EntityType.COW.create(h.getLevel());
            dev.ironsnouveau.compat.apprentice.MistActors.tick(cow);
            h.assertTrue(!dev.ironsnouveau.compat.apprentice.MistActors.active(cow),"Absent Apprentice has no NPC mist behavior");
        }
        h.assertTrue(!IronsNouveau.forms().isEmpty()&&!IronsNouveau.glyphs().isEmpty(),"Iron's own glyphs still register");h.succeed();
    }
}
