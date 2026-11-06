package dev.ironsnouveau;

import com.hollingsworth.arsnouveau.api.spell.AbstractSpellPart;
import com.hollingsworth.arsnouveau.api.spell.SpellSchool;
import com.hollingsworth.arsnouveau.api.spell.SpellSchools;
import java.util.LinkedHashSet;
import java.util.List;

/** Approximate native Ars defaults, independent of Conflux's data-driven schools.
 * Applied once at registration; future integrations may replace either membership later. */
public final class ArsSchoolAssignments {
    private ArsSchoolAssignments() {}
    private static final SpellSchool ANIMA = anima();

    // Ars 4 does not expose NECROMANCY. Do not manufacture a disconnected school
    // or add an Elemental dependency; use Manipulation on that platform.
    private static SpellSchool anima() {
        try { return (SpellSchool) SpellSchools.class.getField("NECROMANCY").get(null); }
        catch (ReflectiveOperationException absentInArs4) { return SpellSchools.MANIPULATION; }
    }

    /** Read optional spell instances only after registries have finished, never in item registration. */
    public static void configureNativeDefaults() {
        for (var glyph : GlyphCatalog.glyphs()) {
            if (!glyph.nativeSelf()) continue;
            try { replace(glyph, List.of(nativeDefault(glyph.definition().spellId()))); }
            catch (RuntimeException | LinkageError unavailableMetadata) {
                org.slf4j.LoggerFactory.getLogger(ArsSchoolAssignments.class).warn(
                        "Cannot classify optional spell {}; retaining default school", glyph.definition().spellId(), unavailableMetadata);
            }
        }
    }

    private static SpellSchool nativeDefault(net.minecraft.resources.ResourceLocation spellId) {
        var nativeSchool = io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(spellId).getSchoolType();
        if (nativeSchool == null || nativeSchool.getId() == null) return SpellSchools.MANIPULATION;
        return switch (nativeSchool.getId().toString()) {
            case "irons_spellbooks:fire" -> SpellSchools.ELEMENTAL_FIRE;
            case "irons_spellbooks:ice" -> SpellSchools.ELEMENTAL_WATER;
            case "irons_spellbooks:lightning" -> SpellSchools.ELEMENTAL_AIR;
            case "irons_spellbooks:nature" -> SpellSchools.ELEMENTAL_EARTH;
            case "irons_spellbooks:blood" -> ANIMA;
            case "irons_spellbooks:holy" -> SpellSchools.ABJURATION;
            case "irons_spellbooks:evocation" -> SpellSchools.CONJURATION;
            default -> SpellSchools.MANIPULATION;
        };
    }

    public static List<SpellSchool> schools(String key) {
        return switch (key) {
            case "irons_spellbooks:heal", "irons_spellbooks:greater_heal", "irons_spellbooks:healing_circle", "irons_spellbooks:blessing_of_life",
                    "irons_spellbooks:cloud_of_regeneration", "irons_spellbooks:gluttony", "irons_spellbooks:blight", "apprenticecodex:bloody_arrow",
                    "apprenticecodex:blood_brand", "apprenticecodex:higanbana" -> List.of(ANIMA);
            case "irons_spellbooks:fortify", "irons_spellbooks:cleanse", "irons_spellbooks:shield", "irons_spellbooks:angel_wing",
                    "apprenticecodex:force_field", "apprenticecodex:mystic_shield" -> List.of(SpellSchools.ABJURATION);
            case "irons_spellbooks:oakskin" -> List.of(SpellSchools.ABJURATION, SpellSchools.ELEMENTAL_EARTH);
            case "irons_spellbooks:haste", "irons_spellbooks:slow", "irons_spellbooks:invisibility", "irons_spellbooks:counterspell",
                    "irons_spellbooks:wololo", "irons_spellbooks:echoing_strikes", "irons_spellbooks:sunbeam", "irons_spellbooks:guiding_bolt",
                    "irons_spellbooks:divine_smite", "irons_spellbooks:wisp", "apprenticecodex:sacred_arrow", "apprenticecodex:mage_light",
                    "apprenticecodex:wizardlamp", "apprenticecodex:sense_evil", "apprenticecodex:mana_mending", "apprenticecodex:mana_charge",
                    "apprenticecodex:lock_on_ray", "apprenticecodex:illuminate_stellar", "apprenticecodex:unite_luna", "apprenticecodex:arcane_blast",
                    "apprenticecodex:arcane_beam", "apprenticecodex:mana_slash", "apprenticecodex:wavering_star", "apprenticecodex:long_stride",
                    "apprenticecodex:personal_shelf", "apprenticecodex:remote_eye", "apprenticecodex:auto_magnet", "apprenticecodex:mantis_leap",
                    "apprenticecodex:rift_hole", "apprenticecodex:anchor_blink", "apprenticecodex:servant_gaze", "apprenticecodex:quick_blink",
                    "apprenticecodex:search_beacon", "apprenticecodex:tamers_pocket", "apprenticecodex:treasure_divination", "apprenticecodex:compound_phial",
                    "apprenticecodex:extract", "apprenticecodex:deep_sensor", "apprenticecodex:echo_arrow", "apprenticecodex:moon_light",
                    "apprenticecodex:mana_transcription", "apprenticecodex:palette_shift", "apprenticecodex:echo_cast", "apprenticecodex:otherworld_lens" -> List.of(SpellSchools.MANIPULATION);
            case "irons_spellbooks:blood_step", "apprenticecodex:mist_form", "apprenticecodex:soul_conversion" -> List.of(ANIMA, SpellSchools.MANIPULATION);
            case "irons_spellbooks:frost_step" -> List.of(SpellSchools.ELEMENTAL_WATER, SpellSchools.MANIPULATION);
            case "irons_spellbooks:summon_vex", "irons_spellbooks:raise_dead", "irons_nouveau:undead_rift" -> List.of(SpellSchools.CONJURATION, ANIMA);
            case "irons_spellbooks:summon_horse", "irons_spellbooks:summon_swords", "irons_spellbooks:lob_creeper", "irons_spellbooks:chain_creeper",
                    "irons_spellbooks:scapegoat", "irons_spellbooks:spectral_hammer", "apprenticecodex:quick_arms", "apprenticecodex:commence_fire",
                    "apprenticecodex:breaching_enemy", "apprenticecodex:bullet_stream", "apprenticecodex:dual_acrobat", "apprenticecodex:fly_swatter",
                    "apprenticecodex:idol_reconstruction", "apprenticecodex:archer_multiple", "apprenticecodex:feather_rush", "apprenticecodex:slash_blade",
                    "apprenticecodex:precision_jack", "apprenticecodex:auto_turret", "apprenticecodex:companion_trunk", "apprenticecodex:bound_sword",
                    "apprenticecodex:bound_bow", "apprenticecodex:silent_assassin", "apprenticecodex:lethal_assault", "apprenticecodex:tiro_volley",
                    "apprenticecodex:edge_dancer", "apprenticecodex:linear_build" -> List.of(SpellSchools.CONJURATION);
            case "irons_spellbooks:summon_polar_bear" -> List.of(SpellSchools.CONJURATION, SpellSchools.ELEMENTAL_WATER);
            case "irons_spellbooks:root", "irons_spellbooks:spider_aspect", "apprenticecodex:heavenly_fist", "apprenticecodex:terra_resonance",
                    "apprenticecodex:earth_forge", "apprenticecodex:harvest_moon" -> List.of(SpellSchools.ELEMENTAL_EARTH);
            case "irons_spellbooks:firefly_swarm", "apprenticecodex:tiny_lumberjack", "apprenticecodex:world_flatter", "apprenticecodex:grind_runner" -> List.of(SpellSchools.CONJURATION, SpellSchools.ELEMENTAL_EARTH);
            case "irons_spellbooks:firecracker", "irons_nouveau:fiery_dagger", "irons_nouveau:dagger_zone", "irons_nouveau:ring_of_fire",
                    "irons_nouveau:ominous_fire_orb", "apprenticecodex:magic_spear", "apprenticecodex:artisan_smash", "apprenticecodex:thermal_process",
                    "apprenticecodex:thermal_slice", "apprenticecodex:catch_flame" -> List.of(SpellSchools.ELEMENTAL_FIRE);
            case "irons_nouveau:expulsion", "apprenticecodex:lightning_arrow", "apprenticecodex:shock", "apprenticecodex:shiden",
                    "apprenticecodex:sky_edge", "apprenticecodex:field_overseer", "apprenticecodex:fujin" -> List.of(SpellSchools.ELEMENTAL_AIR);
            case "apprenticecodex:frost_rune", "apprenticecodex:inscribe_ice", "apprenticecodex:totem_of_permafrost", "apprenticecodex:lunar_aim" -> List.of(SpellSchools.ELEMENTAL_WATER);
            case "apprenticecodex:combustion_jet" -> List.of(SpellSchools.ELEMENTAL_FIRE, SpellSchools.ELEMENTAL_AIR);
            case "apprenticecodex:phalanx_charge" -> List.of(SpellSchools.ABJURATION, SpellSchools.CONJURATION);
            case "apprenticecodex:divine_possession", "apprenticecodex:mirage_avoidance" -> List.of(SpellSchools.ABJURATION, SpellSchools.MANIPULATION);
            case "apprenticecodex:assist_wings", "apprenticecodex:demicreator_wings", "apprenticecodex:spectral_wing" -> List.of(SpellSchools.ELEMENTAL_AIR, SpellSchools.MANIPULATION);
            case "apprenticecodex:manifestation_grimoire" -> List.of(SpellSchools.CONJURATION, SpellSchools.MANIPULATION);
            case "apprenticecodex:call_broom" -> List.of(SpellSchools.CONJURATION, SpellSchools.ELEMENTAL_AIR);
            case "apprenticecodex:healing_bloom" -> List.of(SpellSchools.ELEMENTAL_EARTH, ANIMA);
            case "apprenticecodex:graced_rain" -> List.of(SpellSchools.ELEMENTAL_WATER, ANIMA);
            default -> List.of();
        };
    }

    public static void apply(AbstractSpellPart part, String key) {
        var schools = schools(key);
        if (schools.isEmpty()) return; // Preserve explicit defaults for unknown external abilities.
        replace(part, schools);
    }

    private static void replace(AbstractSpellPart part, List<SpellSchool> schools) {
        for (var old : List.copyOf(part.spellSchools)) old.getSpellParts().remove(part);
        part.spellSchools.clear();
        for (var school : new LinkedHashSet<>(schools)) {
            part.spellSchools.add(school);
            school.addSpellPart(part);
        }
    }

    public static void apply(AbstractSpellPart part) {
        apply(part, part.getRegistryName().getPath());
    }
}
