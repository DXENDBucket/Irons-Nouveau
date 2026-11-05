package dev.ironsnouveau.platform;

import dev.ironsnouveau.GlyphCatalog;
import dev.ironsnouveau.compat.NativeSpellIndex;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegisterEvent;

public final class NativeSelfRegistration {
    private NativeSelfRegistration() {}
    public static void register(IEventBus bus) { bus.addListener(NativeSelfRegistration::items); }
    private static void items(RegisterEvent event) {
        if(!event.getRegistryKey().equals(Registries.ITEM))return;
        for(var id:NativeSpellIndex.spells()) {
            var manual=dev.ironsnouveau.compat.wind.WindManualCatalog.register(id);
            if(manual==null)manual=dev.ironsnouveau.compat.apprentice.ApprenticeManualCatalog.register(id);
            var glyph=manual!=null?manual:GlyphCatalog.addNative(id);
            if(glyph!=null) {
                event.register(Registries.ITEM,glyph.getRegistryName(),glyph::getGlyph);
                // A manual adapter may expose additional projectile forms of the same native spell.
                for(var form:GlyphCatalog.forms()) if(form.spellId().equals(id)&&form!=glyph)
                    event.register(Registries.ITEM,form.getRegistryName(),form::getGlyph);
                for(var variant:GlyphCatalog.glyphs()) if(variant.definition().spellId().equals(id)&&variant!=glyph)
                    event.register(Registries.ITEM,variant.getRegistryName(),variant::getGlyph);
            }
        }
    }
}
