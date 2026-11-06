package dev.ironsnouveau.compat.apprentice;

import com.hollingsworth.arsnouveau.api.spell.*;
import dev.ironsnouveau.GlyphCatalog;
import dev.ironsnouveau.compat.NativeSpellIndex;
import dev.ironsnouveau.glyph.NativeFormAugment;
import net.minecraft.resources.ResourceLocation;

/** Only explicitly implemented adapters intercept the generic fallback. Native types load lazily. */
public final class ApprenticeManualCatalog {
    public static boolean owns(ResourceLocation id) {
        return id != null && id.getNamespace().equals("apprenticecodex") && java.util.Set.of("bloody_arrow", "blood_brand", "higanbana", "mist_form", "frost_rune", "inscribe_ice", "totem_of_permafrost", "lunar_aim", "magic_spear", "artisan_smash", "thermal_process", "thermal_slice", "catch_flame", "combustion_jet", "lightning_arrow", "shock", "shiden", "sky_edge", "quick_arms", "commence_fire", "breaching_enemy", "bullet_stream", "dual_acrobat", "fly_swatter", "field_overseer", "sacred_arrow", "mage_light", "wizardlamp", "sense_evil", "mana_mending", "mana_charge", "lock_on_ray", "phalanx_charge", "force_field", "mystic_shield", "illuminate_stellar", "unite_luna", "divine_possession", "idol_reconstruction", "arcane_blast", "arcane_beam", "mana_slash", "wavering_star", "assist_wings", "long_stride", "mirage_avoidance", "personal_shelf", "remote_eye", "manifestation_grimoire", "auto_magnet","mantis_leap","rift_hole","demicreator_wings","anchor_blink","servant_gaze","quick_blink","archer_multiple","feather_rush","slash_blade","precision_jack","auto_turret","companion_trunk","bound_sword","bound_bow","silent_assassin","lethal_assault","fujin","tiro_volley","search_beacon","tamers_pocket","edge_dancer","linear_build","call_broom","healing_bloom","graced_rain","heavenly_fist","terra_resonance","earth_forge","harvest_moon","treasure_divination","tiny_lumberjack","world_flatter","grind_runner","compound_phial","extract","deep_sensor","spectral_wing","echo_arrow","moon_light","mana_transcription","palette_shift","echo_cast","otherworld_lens","soul_conversion").contains(id.getPath());
    }
    public static AbstractSpellPart register(ResourceLocation id) {
        return owns(id) ? Loaded.register(id) : null;
    }
    private static final class Loaded {
        static AbstractSpellPart evocationWeapons(ResourceLocation id){
            var kind=switch(id.getPath()){case "silent_assassin"->GunKind.SILENT;case "lethal_assault"->GunKind.LETHAL;default->GunKind.FUJIN;};
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.CONJURATION,false,kind.continuous(),new GunAdapter(kind,false)));
        }
        static AbstractSpellPart evocationTools(ResourceLocation id) {
            dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()) {
                case "auto_turret" -> new AutoTurretAdapter();
                case "companion_trunk" -> new CompanionTrunkAdapter();
                default -> new BoundWeaponAdapter(id.getPath().equals("bound_bow"));
            };
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),
                1,0,SpellTier.ONE,SpellSchools.CONJURATION,false,id.getPath().startsWith("bound_"),adapter));
        }
        static AbstractSpellPart evocation(ResourceLocation id) {
            if(id.getPath().equals("feather_rush")) GlyphCatalog.addForm(new NativeFormAugment(
                dev.ironsnouveau.platform.Locations.id("irons_nouveau","glyph_native/apprenticecodex/feather_rush_projectile"),
                id,id.getPath(),SpellSchools.CONJURATION,new FeatherProjectileAdapter(),0,SpellTier.ONE));
            dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()) {
                case "archer_multiple" -> new ArcherMultipleAdapter();
                case "feather_rush" -> new FeatherRushAdapter();
                default -> new EvocationBladeAdapter(id.getPath().equals("precision_jack"));
            };
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),
                1,0,SpellTier.ONE,SpellSchools.CONJURATION,false,
                java.util.Set.of("archer_multiple","feather_rush").contains(id.getPath()),adapter));
        }
        static AbstractSpellPart enderFinal(ResourceLocation id) {
            dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()) {
                case "mantis_leap" -> new MantisLeapAdapter();
                case "rift_hole" -> new RiftHoleAdapter();
                case "demicreator_wings" -> new DemicreatorWingsAdapter();
                case "anchor_blink" -> new AnchorBlinkAdapter();
                case "servant_gaze" -> new ServantGazeAdapter();
                default -> new QuickBlinkAdapter();
            };
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),
                    1,0,SpellTier.ONE,SpellSchools.MANIPULATION,false,
                    java.util.Set.of("rift_hole","demicreator_wings","servant_gaze").contains(id.getPath()),adapter));
        }
        static AbstractSpellPart enderUtility(ResourceLocation id) {
            dev.ironsnouveau.api.LocationSpellAdapter adapter = switch (id.getPath()) {
                case "remote_eye" -> new RemoteEyeAdapter();
                case "manifestation_grimoire" -> new ManifestGrimoireAdapter();
                default -> new AutoMagnetAdapter();
            };
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),
                    id, id.getPath(), 1, 0, SpellTier.ONE, SpellSchools.MANIPULATION, false,
                    id.getPath().equals("remote_eye"), adapter));
        }
        static AbstractSpellPart enderSupport(ResourceLocation id) {
            dev.ironsnouveau.api.LocationSpellAdapter adapter = switch (id.getPath()) {
                case "long_stride" -> new LongStrideAdapter();
                case "personal_shelf" -> new PersonalShelfAdapter();
                default -> new EnderPlayerMotionAdapter();
            };
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),
                    id, id.getPath(), 1, 0, SpellTier.ONE, SpellSchools.MANIPULATION, false,
                    id.getPath().equals("long_stride"), adapter));
        }
        static AbstractSpellPart ender(ResourceLocation id){
            if(id.getPath().equals("mana_slash")) GlyphCatalog.addForm(new NativeFormAugment(dev.ironsnouveau.platform.Locations.id("irons_nouveau","glyph_native/apprenticecodex/mana_slash_projectile"),id,id.getPath(),SpellSchools.MANIPULATION,new ManaSlashAdapter(),0,SpellTier.ONE));
            dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()){
                case "arcane_blast"->new ArcaneBlastAdapter();case "arcane_beam"->new ArcaneBeamAdapter();case "mana_slash"->new ManaSlashAdapter();default->new WaveringStarAdapter();
            };
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.MANIPULATION,id.getPath().equals("arcane_blast"),id.getPath().equals("arcane_beam"),adapter));
        }
        static AbstractSpellPart holy(ResourceLocation id){
            if(id.getPath().equals("divine_possession"))
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ABJURATION,false,true,new DivinePossessionAdapter()));
            if(id.getPath().equals("idol_reconstruction"))
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ABJURATION,false,false,new HolyChannelAdapter(HolyChannelAdapter.Kind.IDOL)));
            if(java.util.Set.of("illuminate_stellar","unite_luna").contains(id.getPath()))
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ABJURATION,false,false,new CelestialAdapter(id.getPath().equals("unite_luna"))));
            if(id.getPath().equals("sacred_arrow")){
                var form=new NativeFormAugment(NativeSpellIndex.glyphId(id),id,id.getPath(),SpellSchools.ABJURATION,new SacredArrowAdapter(),0,SpellTier.ONE);GlyphCatalog.addForm(form);return form;
            }
            if(java.util.Set.of("phalanx_charge","force_field","mystic_shield").contains(id.getPath())) {
                var kind=switch(id.getPath()){case "phalanx_charge"->HolyDefenseAdapter.Kind.PHALANX;case "force_field"->HolyDefenseAdapter.Kind.FIELD;default->HolyDefenseAdapter.Kind.MYSTIC;};
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ABJURATION,false,true,new HolyDefenseAdapter(kind)));
            }
            boolean channel=java.util.Set.of("mana_mending","mana_charge","lock_on_ray").contains(id.getPath());
            dev.ironsnouveau.api.LocationSpellAdapter adapter=channel?new HolyChannelAdapter(switch(id.getPath()){case "mana_mending"->HolyChannelAdapter.Kind.MENDING;case "mana_charge"->HolyChannelAdapter.Kind.CHARGE;default->HolyChannelAdapter.Kind.RAY;}):id.getPath().equals("sense_evil")?new SenseEvilAdapter():new HolyLightAdapter(id.getPath().equals("wizardlamp"));
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ABJURATION,id.getPath().equals("lock_on_ray"),channel,adapter));
        }
        static AbstractSpellPart guns(ResourceLocation id){
            if(id.getPath().equals("field_overseer"))return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL_AIR,false,true,new FieldOverseerAdapter()));
            if(id.getPath().equals("fly_swatter"))return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL_AIR,true,false,new MissileSalvoAdapter()));
            var kind=java.util.Arrays.stream(GunKind.values()).filter(k->k.id.equals(id.getPath())).findFirst().orElseThrow();
            if(kind==GunKind.QUICK||kind==GunKind.RIFLE)GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(dev.ironsnouveau.platform.Locations.id("irons_nouveau","glyph_native/apprenticecodex/"+id.getPath()+"_shot"),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL_AIR,false,false,new GunAdapter(kind,true)));
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL_AIR,false,kind.continuous(),new GunAdapter(kind,false)));
        }
        static AbstractSpellPart lightning(ResourceLocation id){
            boolean arrow=id.getPath().equals("lightning_arrow");
            if(arrow||id.getPath().equals("sky_edge")){
                var form=new NativeFormAugment(arrow?NativeSpellIndex.glyphId(id):dev.ironsnouveau.platform.Locations.id("irons_nouveau","glyph_native/apprenticecodex/sky_edge_projectile"),id,id.getPath(),SpellSchools.ELEMENTAL_AIR,new LightningProjectileAdapter(arrow),0,SpellTier.ONE);
                GlyphCatalog.addForm(form);if(arrow)return form;
            }
            dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()){
                case "shock"->new ShockAdapter();case "shiden"->new ShidenAdapter();case "sky_edge"->new SkyEdgeAdapter();default->throw new IllegalArgumentException(id.toString());
            };
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL_AIR,id.getPath().equals("shock"),false,adapter));
        }
        static AbstractSpellPart fire(ResourceLocation id){
            boolean spear=id.getPath().equals("magic_spear");
            if(spear||id.getPath().equals("artisan_smash")){
                var form=new NativeFormAugment(spear?NativeSpellIndex.glyphId(id):dev.ironsnouveau.platform.Locations.id("irons_nouveau","glyph_native/apprenticecodex/artisan_smash_projectile"),id,id.getPath(),SpellSchools.ELEMENTAL_FIRE,new FireProjectileAdapter(spear),0,SpellTier.ONE);
                GlyphCatalog.addForm(form);if(spear)return form;
            }
            dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()){
                case "artisan_smash"->new ArtisanSmashAdapter();case "combustion_jet"->new CombustionJetAdapter();
                case "catch_flame"->new CatchFlameAdapter();case "thermal_process"->new ThermalWeaponAdapter(true);
                case "thermal_slice"->new ThermalWeaponAdapter(false);default->throw new IllegalArgumentException(id.toString());
            };
            return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL_FIRE,id.getPath().equals("catch_flame"),java.util.Set.of("thermal_process","combustion_jet").contains(id.getPath()),adapter));
        }
        static AbstractSpellPart register(ResourceLocation id) {
            if (java.util.Set.of("palette_shift", "echo_cast", "otherworld_lens", "soul_conversion").contains(id.getPath())) {
                dev.ironsnouveau.api.LocationSpellAdapter adapter = id.getPath().equals("otherworld_lens") ? new OtherworldLensAdapter()
                        : new EldritchEquipmentAdapter(switch (id.getPath()) {
                            case "palette_shift" -> EldritchEquipmentAdapter.Kind.PALETTE;
                            case "echo_cast" -> EldritchEquipmentAdapter.Kind.ECHO;
                            default -> EldritchEquipmentAdapter.Kind.SOUL;
                        });
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id), id, id.getPath(),
                        1, 0, SpellTier.ONE, SpellSchools.MANIPULATION, false, id.getPath().equals("otherworld_lens"), adapter));
            }
            if (java.util.Set.of("moon_light", "mana_transcription").contains(id.getPath())) {
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id), id, id.getPath(),
                        1, 0, SpellTier.ONE, SpellSchools.MANIPULATION, false, false,
                        id.getPath().equals("moon_light") ? new MoonLightAdapter() : new ManaTranscriptionAdapter()));
            }
            if (java.util.Set.of("deep_sensor", "spectral_wing", "echo_arrow").contains(id.getPath())) {
                if (id.getPath().equals("echo_arrow")) {
                    var glyph = new NativeFormAugment(NativeSpellIndex.glyphId(id), id, id.getPath(), SpellSchools.MANIPULATION,
                            new EchoArrowAdapter(), 0, SpellTier.ONE);
                    GlyphCatalog.addForm(glyph); return glyph;
                }
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id), id, id.getPath(),
                        1, 0, SpellTier.ONE, SpellSchools.MANIPULATION, false, id.getPath().equals("deep_sensor"),
                        new EldritchSupportAdapter(id.getPath().equals("spectral_wing"))));
            }
            if(java.util.Set.of("compound_phial","extract").contains(id.getPath())) {
                boolean extracted=id.getPath().equals("extract");
                var form=new NativeFormAugment(extracted?dev.ironsnouveau.platform.Locations.id("irons_nouveau:glyph_native/apprenticecodex/extract_projectile"):NativeSpellIndex.glyphId(id),id,id.getPath(),SpellSchools.ELEMENTAL,new AlchemyProjectileAdapter(extracted),0,SpellTier.ONE);
                GlyphCatalog.addForm(form);
                if(!extracted)return form;
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL,false,false,new ExtractAdapter()));
            }
            if(java.util.Set.of("tiny_lumberjack","world_flatter","grind_runner").contains(id.getPath())) {
                var kind=switch(id.getPath()){case "tiny_lumberjack"->MachineKind.SAW;case "world_flatter"->MachineKind.DRILL;default->MachineKind.WHEEL;};
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL,false,true,new MachineAdapter(kind)));
            }
            if(java.util.Set.of("earth_forge","harvest_moon","treasure_divination").contains(id.getPath())) {
                dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()) {
                    case "earth_forge" -> new EarthForgeAdapter();
                    case "harvest_moon" -> new HarvestMoonAdapter();
                    default -> new TreasureDivinationAdapter();
                };
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL,false,id.getPath().equals("treasure_divination"),adapter));
            }
            if(java.util.Set.of("healing_bloom","graced_rain","heavenly_fist","terra_resonance").contains(id.getPath())) {
                dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()){
                    case "healing_bloom"->new HealingBloomAdapter();case "graced_rain"->new GracedRainAdapter();
                    case "heavenly_fist"->new HeavenlyFistAdapter();default->new TerraResonanceAdapter();};
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL,false,id.getPath().equals("graced_rain"),adapter));
            }

            if(java.util.Set.of("edge_dancer","linear_build","call_broom").contains(id.getPath())){
                dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()){
                    case "edge_dancer"->new EdgeDancerAdapter();case "linear_build"->new LinearBuildAdapter();default->new CallBroomAdapter();};
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.CONJURATION,false,id.getPath().equals("edge_dancer"),adapter));
            }
            if(java.util.Set.of("tiro_volley","search_beacon","tamers_pocket").contains(id.getPath())){
                dev.ironsnouveau.api.LocationSpellAdapter adapter=switch(id.getPath()){
                    case "tiro_volley"->new TiroVolleyAdapter();case "search_beacon"->new SearchBeaconAdapter();default->new TamersPocketAdapter();};
                return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.CONJURATION,false,id.getPath().equals("tiro_volley"),adapter));
            }
            if(java.util.Set.of("silent_assassin","lethal_assault","fujin").contains(id.getPath()))return evocationWeapons(id);
            if(java.util.Set.of("auto_turret","companion_trunk","bound_sword","bound_bow").contains(id.getPath()))return evocationTools(id);
            if(java.util.Set.of("archer_multiple","feather_rush","slash_blade","precision_jack").contains(id.getPath()))return evocation(id);
            if(java.util.Set.of("mantis_leap","rift_hole","demicreator_wings","anchor_blink","servant_gaze","quick_blink").contains(id.getPath()))return enderFinal(id);
            if(java.util.Set.of("remote_eye","manifestation_grimoire","auto_magnet").contains(id.getPath()))return enderUtility(id);
            if(java.util.Set.of("assist_wings","long_stride","mirage_avoidance","personal_shelf").contains(id.getPath()))return enderSupport(id);
            if(java.util.Set.of("arcane_blast","arcane_beam","mana_slash","wavering_star").contains(id.getPath()))return ender(id);
            if(java.util.Set.of("sacred_arrow","mage_light","wizardlamp","sense_evil","mana_mending","mana_charge","lock_on_ray","phalanx_charge","force_field","mystic_shield","illuminate_stellar","unite_luna","divine_possession","idol_reconstruction").contains(id.getPath()))return holy(id);
            if(java.util.Set.of("quick_arms","commence_fire","breaching_enemy","bullet_stream","dual_acrobat","fly_swatter","field_overseer").contains(id.getPath()))return guns(id);
            if(java.util.Set.of("lightning_arrow","shock","shiden","sky_edge").contains(id.getPath()))return lightning(id);
            if(java.util.Set.of("magic_spear","artisan_smash","thermal_process","thermal_slice","catch_flame","combustion_jet").contains(id.getPath()))return fire(id);
            dev.ironsnouveau.api.LocationSpellAdapter ice = switch(id.getPath()) {
                case "frost_rune" -> new FrostRuneAdapter();
                case "inscribe_ice" -> new InscribeIceAdapter();
                case "totem_of_permafrost" -> new PermafrostAdapter();
                case "lunar_aim" -> new LunarAimAdapter();
                default -> null;
            };
            if(java.util.Set.of("inscribe_ice","lunar_aim").contains(id.getPath()))
                GlyphCatalog.addForm(new NativeFormAugment(dev.ironsnouveau.platform.Locations.id("irons_nouveau","glyph_native/apprenticecodex/"+id.getPath()+"_projectile"),id,id.getPath(),SpellSchools.ELEMENTAL_WATER,new IceProjectileAdapter(id.getPath().equals("lunar_aim")),0,SpellTier.ONE));
            if(ice!=null) return GlyphCatalog.addManual(new dev.ironsnouveau.api.GlyphDefinition(
                NativeSpellIndex.glyphId(id),id,id.getPath(),1,0,SpellTier.ONE,SpellSchools.ELEMENTAL_WATER,
                !id.getPath().equals("inscribe_ice"),java.util.Set.of("frost_rune","totem_of_permafrost").contains(id.getPath()),ice));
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
