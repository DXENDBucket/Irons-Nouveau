package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import dev.ironsnouveau.glyph.BridgeGlyph;
import dev.ironsnouveau.platform.Locations;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;

/** Prepared regression cases; running them requires the optional Apprentice test environment. */
@GameTestHolder("irons_nouveau_apprentice_holy_final")
@PrefixGameTestTemplate(false)
public final class ApprenticeHolyFinalGameTests {
    @GameTest(template="empty")
    public static void equipmentAndAlly(GameTestHelper h) {
        var caster=cow(h,1,1);var ally=cow(h,4,4);
        ApprenticeFireCases.ally(h,caster,ally);
        var mana=new AtomicInteger(10000);
        ApprenticeFireCases.apply(h,caster,"divine_possession",new EntityHitResult(ally),mana);
        h.assertTrue(mana.get()==10000,"Missing robe is unpaid");
        var slots=new EquipmentSlot[]{EquipmentSlot.HEAD,EquipmentSlot.CHEST,EquipmentSlot.LEGS,EquipmentSlot.FEET};
        var pieces=new String[]{"ribbon","robe","leggings","boots"};
        for(int i=0;i<slots.length;i++)ally.setItemSlot(slots[i],new ItemStack(BuiltInRegistries.ITEM.get(Locations.id("apprenticecodex:element_maiden_robe_"+pieces[i]))));
        ApprenticeFireCases.apply(h,caster,"divine_possession",new EntityHitResult(ally),mana);
        h.assertTrue(ally.hasEffect(jp.aquafactory.apprenticecodex.registry.EffectRegistry.DIVINE_POSSESSION),"Native possession belongs to ally");
        h.assertTrue(!caster.hasEffect(jp.aquafactory.apprenticecodex.registry.EffectRegistry.DIVINE_POSSESSION)&&mana.get()<10000,"Caster pays but does not receive ally status");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void reconstructionRejectsMissingEmblem(GameTestHelper h) {
        var player=HolyTestPlatform.player(h,new AtomicInteger());var mana=new AtomicInteger(10000);
        ApprenticeFireCases.apply(h,player,"idol_reconstruction",new EntityHitResult(player),mana);
        h.assertTrue(mana.get()==10000&&!dev.ironsnouveau.casting.CastSessions.isCasting(player),"Missing emblem cannot start or charge");
        h.succeed();
    }
    @GameTest(template="empty")
    public static void equipmentRecipes(GameTestHelper h) {
        var recipes=new java.util.HashMap<net.minecraft.resources.ResourceLocation,com.google.gson.JsonElement>();
        dev.ironsnouveau.compat.NativeGlyphResources.recipes(recipes);
        for(var name:java.util.List.of("divine_possession","idol_reconstruction")) {
            var glyph=(BridgeGlyph)part(name);
            h.assertTrue(!glyph.nativeSelf(),"Manual effect registered");
            h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Equipment recipe loads");
            h.assertTrue(!recipes.get(glyph.getRegistryName()).toString().contains("spell_scroll"),"Unobtainable scroll not required");
        }
        h.succeed();
    }
}
