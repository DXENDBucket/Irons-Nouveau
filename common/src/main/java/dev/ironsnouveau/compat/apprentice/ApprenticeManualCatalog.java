package dev.ironsnouveau.compat.apprentice;

import com.hollingsworth.arsnouveau.api.spell.*;
import dev.ironsnouveau.GlyphCatalog;
import dev.ironsnouveau.compat.NativeSpellIndex;
import dev.ironsnouveau.glyph.NativeFormAugment;
import net.minecraft.resources.ResourceLocation;

/** Only explicitly implemented adapters intercept the generic fallback. Native types load lazily. */
public final class ApprenticeManualCatalog {
    public static boolean owns(ResourceLocation id) {
        return id != null && id.getNamespace().equals("apprenticecodex") && java.util.Set.of("bloody_arrow", "blood_brand", "higanbana", "mist_form").contains(id.getPath());
    }
    public static AbstractSpellPart register(ResourceLocation id) {
        return owns(id) ? Loaded.register(id) : null;
    }
    private static final class Loaded {
        static AbstractSpellPart register(ResourceLocation id) {
            if (id.getPath().equals("mist_form")) return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(
                    NativeSpellIndex.glyphId(id), id, id.getPath(), 1, 0, SpellTier.ONE,
                    dev.ironsnouveau.platform.GlyphSchools.NECROMANCY, false, true, new MistFormAdapter()));
            if (id.getPath().equals("higanbana")) return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(
                    NativeSpellIndex.glyphId(id), id, id.getPath(), 1, 0, SpellTier.ONE,
                    dev.ironsnouveau.platform.GlyphSchools.NECROMANCY, false, false, new HiganbanaAdapter()));
            var glyph = new NativeFormAugment(NativeSpellIndex.glyphId(id), id, id.getPath(),
                    dev.ironsnouveau.platform.GlyphSchools.NECROMANCY, id.getPath().equals("blood_brand") ? new BloodBrandAdapter() : new BloodyArrowAdapter(), 0, SpellTier.ONE);
            GlyphCatalog.addForm(glyph);
            return glyph;
        }
    }
    private ApprenticeManualCatalog() {}
}
