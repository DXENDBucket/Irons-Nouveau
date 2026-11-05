package dev.ironsnouveau.config;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.ModConfigSpec;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Server-owned policy, synchronized by NeoForge. Craft history remains intact across mode changes. */
public final class SpellLevelConfig {
    public enum Mode { PERSONAL_SCROLL, FIXED }
    public enum LearningMode { SCROLL_CRAFTING, ARS }
    public enum ChantMode { MAXIMUM, SUM }
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.EnumValue<Mode> MODE;
    public static final ModConfigSpec.IntValue DEFAULT_LEVEL;
    public static final ModConfigSpec.ConfigValue<List<? extends String>> SPELL_LEVELS;
    public static final ModConfigSpec.BooleanValue CREATIVE_NATIVE_MAX;
    public static final ModConfigSpec.EnumValue<LearningMode> LEARNING_MODE;
    public static final ModConfigSpec.BooleanValue CHANTING_ENABLED;
    public static final ModConfigSpec.EnumValue<ChantMode> CHANTING_MODE;
    public static final ModConfigSpec.BooleanValue COOLDOWNS_ENABLED;
    public static final ModConfigSpec.BooleanValue MOVEMENT_ENABLED;
    public static final ModConfigSpec.BooleanValue USE_IRON_MANA;
    public static final ModConfigSpec.BooleanValue NATIVE_SELF_ENABLED;
    public static final ModConfigSpec.BooleanValue SHOW_ARS_N_SPELLS_NOTICE;
    public static final ModConfigSpec.BooleanValue ARMOR_FUSION_ENABLED;
    public static final ModConfigSpec.DoubleValue ARS_ARMOR_TOUGHNESS_PER_TIER;
    private static List<? extends String> cachedEntries = List.of();
    private static Map<ResourceLocation, Integer> cachedLevels = Map.of();

    public static final ModConfigSpec.IntValue ICE_SHOT_MANA_DIVISOR,ICE_SHOT_CHANT_DIVISOR,ICE_SHOT_COOLDOWN_DIVISOR,SKY_SHOT_MANA_DIVISOR,SKY_SHOT_CHANT_DIVISOR,SKY_SHOT_COOLDOWN_DIVISOR,GUN_SHOT_MANA_DIVISOR,GUN_SHOT_CHANT_DIVISOR,GUN_SHOT_COOLDOWN_DIVISOR;
    static {
        var builder = new ModConfigSpec.Builder();
        builder.comment("Iron spell base levels used by Ars glyphs. Amplify/Dampen apply after this policy.").push("spell_levels");
        MODE = builder.comment("PERSONAL_SCROLL: highest native scroll personally crafted/upgraded (existing behavior).",
                "FIXED: configured default level, with optional overrides for individual Iron spell IDs.")
                .defineEnum("mode", Mode.PERSONAL_SCROLL);
        DEFAULT_LEVEL = builder.comment("Base level for spells without an override in FIXED mode. Not limited to the native scroll maximum.")
                .defineInRange("default_level", 1, 1, Integer.MAX_VALUE);
        SPELL_LEVELS = builder.comment("Used only in FIXED mode. Format: namespace:spell_id=positive_integer.",
                "Example: [\"irons_spellbooks:firebolt=3\", \"irons_spellbooks:heal=2\"]. Last duplicate wins.",
                "Use Iron spell IDs, not irons_nouveau:glyph_* IDs. Unknown but well-formed IDs are harmless.")
                .defineListAllowEmpty("overrides", List::of, () -> "irons_spellbooks:firebolt=1", SpellLevelConfig::validEntry);
        CREATIVE_NATIVE_MAX = builder.comment("Keep the existing creative-mode native maximum. Set false to use the selected level policy in creative too.")
                .define("creative_native_max", true);
        builder.pop();
        builder.push("learning");
        LEARNING_MODE = builder.comment("Independent of spell_levels.mode.",
                "SCROLL_CRAFTING: personally craft/upgrade a native Iron scroll to unlock its glyph (optional).",
                "ARS: use Ars learned-glyph records and glyph items. Scribe recipes consume a matching Iron scroll and a source gem.",
                "ARS permits Iron glyphs in normal Ars random loot. Neither mode auto-teaches every glyph.")
                .defineEnum("mode", LearningMode.ARS);
        builder.pop();
        builder.push("chanting");
        CHANTING_ENABLED = builder.comment("Add a pre-cast chant to active Ars casts containing Iron & Nouveau glyphs.",
                "False restores immediate casting. Pure Ars/addon spells and subsequent hit/passive triggers are unchanged.")
                .define("enabled", true);
        CHANTING_MODE = builder.comment("MAXIMUM: longest Iron chant in the recipe. SUM: add each Iron glyph occurrence.",
                "Both use native Iron effective cast times, including cast-time reduction and the resolved spell level.",
                "Instant spells and continuous channel durations contribute no pre-cast time. Split copies do not multiply it.")
                .defineEnum("mode", ChantMode.MAXIMUM);
        builder.pop();
        builder.push("cooldowns");
        COOLDOWNS_ENABLED = builder.comment("Native Iron cooldowns for player casts containing Iron & Nouveau glyphs. Enabled by default.",
                "Shared with native Iron spellbooks and across Ars recipes; uses Iron cooldown reduction, events and synchronization.",
                "Check before chanting and again on release. Successful release starts each distinct spell's cooldown once.",
                "Existing projectiles, split branches and continuous effects keep running and paying mana normally.",
                "Includes active caster tools, bows/crossbows and Enchanter's Sword magic; automatic turrets and passive equipment are unchanged.",
                "Creative follows Iron's creative cooldown setting. False preserves previous bridge behavior.")
                .define("enabled", true);
        builder.pop();
        builder.push("movement");
        MOVEMENT_ENABLED = builder.comment("Use native Iron player movement restrictions during bridge chanting, player-anchored breaths and telekinesis.",
                "Restricts the actual breathing player, not a remote caster. Mob- and block-position breaths restrict nobody.",
                "Reuses Iron input scaling and CASTING_MOVESPEED. Non-player entities receive no additional restriction.",
                "Multiple bridge casts never multiply this penalty. False disables only bridge restrictions, not native Iron casting.")
                .define("enabled", true);
        builder.pop();
        builder.push("apprentice_single_projectiles");
        ICE_SHOT_MANA_DIVISOR=builder.comment("Inscribe Ice and Lunar Aim single-projectile glyphs only. 0 divides by the native volley count at this level; 1 keeps full native cost.").defineInRange("mana_divisor",0,0,1000);
        ICE_SHOT_CHANT_DIVISOR=builder.comment("0 uses native volley count; 1 keeps full wind-up. Native cast speed modifiers still apply.").defineInRange("chant_divisor",0,0,1000);
        ICE_SHOT_COOLDOWN_DIVISOR=builder.comment("0 uses native volley count; 1 keeps full cooldown. Shares native cooldown; mixed full-volley recipes keep the longer cooldown.").defineInRange("cooldown_divisor",0,0,1000);
        SKY_SHOT_MANA_DIVISOR=builder.comment("Sky Edge single-sword glyph only: 0 divides by native volley count at this level; 1 keeps full native cost.").defineInRange("sky_edge_mana_divisor",0,0,1000);
        SKY_SHOT_CHANT_DIVISOR=builder.comment("Sky Edge single sword: 0 divides native wind-up by volley count; 1 keeps full wind-up.").defineInRange("sky_edge_chant_divisor",0,0,1000);
        SKY_SHOT_COOLDOWN_DIVISOR=builder.comment("Sky Edge single sword: 0 divides cooldown by volley count; 1 keeps full cooldown. Full volley and single sword share the native cooldown.").defineInRange("sky_edge_cooldown_divisor",0,0,1000);
        GUN_SHOT_MANA_DIVISOR=builder.comment("Quick Arms and Commence Fire single-shot effects: 0 uses native total shot count; 1 retains full cost.").defineInRange("gun_mana_divisor",0,0,1000);
        GUN_SHOT_CHANT_DIVISOR=builder.comment("0 divides the single-shot wind-up by native total shot count; 1 retains full wind-up.").defineInRange("gun_chant_divisor",0,0,1000);
        GUN_SHOT_COOLDOWN_DIVISOR=builder.comment("0 divides the single-shot cooldown by native total shot count; full volleys share the same cooldown.").defineInRange("gun_cooldown_divisor",0,0,1000);
        builder.pop();
        builder.push("mana");
        USE_IRON_MANA = builder.comment("Pay player Iron glyph trigger costs from Iron's native mana pool. Enabled by default.",
                "False restores the Ars caster resource route. Does not change ordinary Ars glyph costs or Hex media costs.",
                "Split affordability and ongoing effects use the same selected pool; creative remains free.",
                "Non-player and fake-player casters retain their previous resource route.")
                .define("use_iron_mana", true);
        builder.pop();
        builder.push("native_self");
        NATIVE_SELF_ENABLED=builder.comment("Enable automatically generated glyphs for external Iron spell registries. Only player self triggers are supported.",
                "Uses native targeting, channel callbacks and recasts. Individual glyphs also have their usual enabled config.")
                .define("enabled",true);
        builder.pop();
        builder.comment("Deprecated: armor fusion and tier toughness have moved to the standalone Ars Fusion mod.", "These historical values are retained for configuration compatibility and no longer create new effects.").push("armor_fusion");
        ARMOR_FUSION_ENABLED = builder.comment("Allow one vanilla-anvil fusion: Ars armor on the left, same-slot Iron armor on the right, for one level.",
                "Disabled by default. Existing fused items retain their data and abilities when new fusion crafting is disabled.",
                "Keeps the Ars item, appearance, threads, upgrades, durability and enchantments; adds donor attributes except armor/toughness and its native spell container.")
                .define("enabled", false);
        ARS_ARMOR_TOUGHNESS_PER_TIER = builder.comment("Optional pack rule for all Ars-perk armor, fused or not. Extra toughness per displayed Ars tier (1, 2, 3...).",
                "Zero leaves native armor unchanged. One grants +1/+2/+3 toughness per piece. Re-equip after changing at runtime.")
                .defineInRange("ars_toughness_per_tier", 0.0, 0.0, 1000.0);
        builder.pop();
        builder.push("compatibility");
        SHOW_ARS_N_SPELLS_NOTICE = builder.comment("Show the one-time login notice when Ars 'n Spells is installed alongside Iron & Nouveau.",
                "False hides only the notice. A hidden notice is not marked as read.")
                .define("show_ars_n_spells_notice", true);
        builder.pop();
        SPEC = builder.build();
    }
    private SpellLevelConfig() {}
    private static <T> T read(ModConfigSpec.ConfigValue<T> value) {
        return SPEC.isLoaded() ? value.get() : value.getDefault();
    }
    public static boolean requiresCrafting() { return read(LEARNING_MODE) == LearningMode.SCROLL_CRAFTING; }
    public static boolean chantingEnabled() { return read(CHANTING_ENABLED); }
    public static ChantMode chantMode() { return read(CHANTING_MODE); }
    public static boolean cooldownsEnabled() { return read(COOLDOWNS_ENABLED); }
    public static boolean movementEnabled() { return read(MOVEMENT_ENABLED); }
    public static boolean useIronMana() { return read(USE_IRON_MANA); }
    public static boolean showArsNSpellsNotice() { return read(SHOW_ARS_N_SPELLS_NOTICE); }
    /** New fusion crafting moved to Ars Fusion. Kept for source/config compatibility only. */
    public static boolean armorFusionEnabled() { return false; }
    public static boolean nativeSelfEnabled() { return read(NATIVE_SELF_ENABLED); }
    public static double arsArmorToughnessPerTier() { return 0.0; }
    public static Mode mode() { return read(MODE); }
    public static boolean creativeNativeMax() { return read(CREATIVE_NATIVE_MAX); }
    public static int configuredLevel(ResourceLocation spell) {
        var entries = read(SPELL_LEVELS);
        // NeoForge config values are cached; rebuild only when the synchronized list changes.
        synchronized (SpellLevelConfig.class) {
            if (!entries.equals(cachedEntries)) {
                var levels = new HashMap<ResourceLocation, Integer>();
                for (var entry : entries) if (validEntry(entry)) {
                    int separator = entry.lastIndexOf('=');
                    levels.put(dev.ironsnouveau.platform.Locations.id(entry.substring(0, separator).trim()),
                            Integer.parseInt(entry.substring(separator + 1).trim()));
                }
                cachedEntries = List.copyOf(entries);
                cachedLevels = Map.copyOf(levels);
            }
            return cachedLevels.getOrDefault(spell, read(DEFAULT_LEVEL));
        }
    }
    public static boolean validEntry(Object value) {
        if (!(value instanceof String entry)) return false;
        int separator = entry.lastIndexOf('=');
        if (separator <= 0) return false;
        String id = entry.substring(0, separator).trim();
        if (ResourceLocation.tryParse(id) == null) return false;
        try { return Integer.parseInt(entry.substring(separator + 1).trim()) > 0; }
        catch (NumberFormatException ignored) { return false; }
    }
}
