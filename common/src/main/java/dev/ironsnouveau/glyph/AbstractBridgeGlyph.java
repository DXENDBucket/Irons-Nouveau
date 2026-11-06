package dev.ironsnouveau.glyph;

import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.items.Glyph;
import com.hollingsworth.arsnouveau.common.spell.augment.*;
import dev.ironsnouveau.api.GlyphAccessEvent;
import dev.ironsnouveau.api.GlyphDefinition;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.TriggerMana;
import dev.arsconflux.api.context.CastContext;
import dev.arsconflux.api.context.CastContexts;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import java.util.Set;

public abstract class AbstractBridgeGlyph extends AbstractEffect implements dev.arsconflux.api.glyph.TriggerPaidGlyph {
    private final GlyphDefinition definition;
    protected AbstractBridgeGlyph(GlyphDefinition definition) {
        super(definition.glyphId(), definition.name());
        this.definition = definition;
        if(definition.adapter() instanceof NativeSelfAdapter)dev.arsconflux.api.glyph.GlyphAbilities.declare(definition.glyphId(),
                Set.of(dev.arsconflux.api.glyph.AbilityTags.UTILITY,dev.arsconflux.api.glyph.AbilityTags.SELF,dev.arsconflux.api.glyph.AbilityTags.PLAYER_ONLY));
        if(definition.adapter() instanceof NativeSelfAdapter)compatibleAugments.removeIf(a->
                !dev.arsconflux.api.glyph.AugmentEquivalence.matches(a,AugmentAmplify.INSTANCE)
                &&!dev.arsconflux.api.glyph.AugmentEquivalence.matches(a,AugmentDampen.INSTANCE));
        if(definition.spellId().getNamespace().equals("apprenticecodex") && java.util.Set.of("frost_rune","inscribe_ice","catch_flame","combustion_jet","thermal_process","thermal_slice","shock","shiden","sky_edge","quick_arms","commence_fire","breaching_enemy","bullet_stream","dual_acrobat","mage_light","wizardlamp","mana_mending","mana_charge","lock_on_ray","phalanx_charge","force_field","mystic_shield","illuminate_stellar","unite_luna","divine_possession","idol_reconstruction","arcane_blast","arcane_beam","mana_slash","wavering_star","assist_wings","long_stride","mirage_avoidance","personal_shelf","remote_eye","manifestation_grimoire","auto_magnet","mantis_leap","rift_hole","demicreator_wings","anchor_blink","servant_gaze","quick_blink","archer_multiple","feather_rush","slash_blade","precision_jack","auto_turret","companion_trunk","bound_sword","bound_bow","silent_assassin","lethal_assault","fujin","tiro_volley","search_beacon","tamers_pocket","edge_dancer","linear_build","call_broom","terra_resonance","treasure_divination","tiny_lumberjack","world_flatter","grind_runner","extract","deep_sensor","spectral_wing","moon_light","mana_transcription","palette_shift","echo_cast","otherworld_lens","soul_conversion").contains(definition.spellId().getPath()))
            compatibleAugments.removeIf(a->dev.arsconflux.api.glyph.AugmentEquivalence.matches(a,AugmentAOE.INSTANCE));
        if(definition.spellId().getNamespace().equals("apprenticecodex")
                && java.util.Set.of("mirage_avoidance","personal_shelf","manifestation_grimoire","tamers_pocket","linear_build","call_broom","spectral_wing","mana_transcription","palette_shift","echo_cast","otherworld_lens","soul_conversion").contains(definition.spellId().getPath()))
            compatibleAugments.removeIf(a -> dev.arsconflux.api.glyph.AugmentEquivalence.matches(a, AugmentAmplify.INSTANCE)
                    || dev.arsconflux.api.glyph.AugmentEquivalence.matches(a, AugmentDampen.INSTANCE));
        spellSchools.add(definition.school());
        definition.school().addSpellPart(this);
        dev.ironsnouveau.ArsSchoolAssignments.apply(this, definition.spellId().toString());
        if (definition.supportsDuration()) {
            compatibleAugments.add(AugmentExtendTime.INSTANCE);
            compatibleAugments.add(AugmentDurationDown.INSTANCE);
        }

    }
    public GlyphDefinition definition() { return definition; }
    public boolean nativeSelf() { return definition.adapter() instanceof NativeSelfAdapter; }
    @Override public boolean isEnabled() {
        if(!super.isEnabled()||(definition!=null&&nativeSelf()&&!dev.ironsnouveau.config.SpellLevelConfig.nativeSelfEnabled()))return false;
        if(definition!=null&&definition.spellId().getNamespace().equals("apprenticecodex")&&definition.spellId().getPath().equals("soul_conversion"))
            return SpellRegistry.getSpell(definition.spellId()).isEnabled();
        return true;
    }
    @Override public String getLocalizationKey() {
        if(definition==null||definition.spellId().getNamespace().equals("irons_spellbooks"))return super.getLocalizationKey();
        if(definition.spellId().getNamespace().equals("apprenticecodex")&&definition.glyphId().getPath().endsWith("_shot"))return "irons_nouveau.apprentice."+definition.spellId().getPath()+".shot.name";
        var spell=SpellRegistry.getSpell(definition.spellId());
        return spell==SpellRegistry.none()?"spell."+definition.spellId().getNamespace()+"."+definition.spellId().getPath():spell.getComponentId();
    }
    @Override public net.minecraft.network.chat.Component getBookDescLang() {
        if(definition!=null&&definition.spellId().getNamespace().equals("apprenticecodex")&&definition.glyphId().getPath().endsWith("_shot"))return net.minecraft.network.chat.Component.translatable("irons_nouveau.apprentice."+definition.spellId().getPath()+".shot.description");
        if(definition!=null && dev.ironsnouveau.compat.apprentice.ApprenticeManualCatalog.owns(definition.spellId()))
            return net.minecraft.network.chat.Component.translatable("irons_nouveau.apprentice."+definition.spellId().getPath());
        if(definition!=null&&dev.ironsnouveau.compat.wind.WindManualCatalog.owns(definition.spellId()))
            return net.minecraft.network.chat.Component.translatable("irons_nouveau.wind."+definition.spellId().getPath());
        return nativeSelf()?net.minecraft.network.chat.Component.translatable("irons_nouveau.native_self.description"):super.getBookDescLang();
    }
    @Override public dev.arsconflux.api.resource.ResourceCharge firstCharge(SpellContext context, java.util.List<AbstractAugment> augments) {
        return dev.ironsnouveau.casting.PresetTools.scoped(context, () -> {
            var caster = CastContext.of(context, null, null).caster();
            if (caster == null) return null; // A client device/dehydrated context cannot identify its account yet.
            int level = dev.ironsnouveau.casting.SpellLevels.resolve(caster, definition.spellId(), augments);
            if(nativeSelf()&&io.redspace.ironsspellbooks.api.magic.MagicData.getPlayerMagicData(caster).getPlayerRecasts().hasRecastForSpell(definition.spellId().toString()))
                return new dev.arsconflux.api.resource.ResourceCharge(TriggerMana.of(context,caster).account(),0);
            return new dev.arsconflux.api.resource.ResourceCharge(TriggerMana.of(context,caster).account(),definition.adapter().manaCost(SpellRegistry.getSpell(definition.spellId()),level,caster));
        });
    }
    @Override public int getDefaultManaCost() { return 0; }
    @Override public int getCastingCost() { return 0; }
    @Override public SpellTier defaultTier() { return SpellTier.ONE; }
    // Mastery belongs to Iron scroll crafting; old Ars tier configs must not add another gate.
    @Override public SpellTier getConfigTier() { return SpellTier.ONE; }
    @Override public boolean shouldShowInUnlock() { return !dev.ironsnouveau.config.SpellLevelConfig.requiresCrafting(); }
    @Override protected Set<AbstractAugment> getCompatibleAugments() {
        return Set.of(AugmentAmplify.INSTANCE, AugmentDampen.INSTANCE, AugmentAOE.INSTANCE);
    }

    @Override public Glyph getGlyph() {
        if (glyphItem == null) glyphItem = new Glyph(this) {
            @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
                if (!level.isClientSide && !permitted(player, dev.ironsnouveau.casting.SpellLevels.DEFAULT, GlyphAccessEvent.Action.LEARN))
                    return InteractionResultHolder.fail(player.getItemInHand(hand));
                return super.use(level, player, hand);
            }
        };
        return glyphItem;
    }
    public boolean permitted(LivingEntity caster, int level, GlyphAccessEvent.Action action) {
        var spell = SpellRegistry.getSpell(definition.spellId());
        return spell != SpellRegistry.none() && spell.isEnabled()
                && GlyphAccessEvent.allowed(caster, definition.glyphId(), definition.spellId(), level, action);
    }
    @Override public void onResolve(HitResult hit, Level world, LivingEntity caster, SpellStats stats,
                                    SpellContext context, SpellResolver resolver) {
        if (!(world instanceof ServerLevel) || !isEnabled()) return;
        dev.ironsnouveau.casting.PresetTools.scoped(context, () -> {
            resolve(hit, world, caster, stats, context, resolver); return null;
        });
    }
    private void resolve(HitResult hit, Level world, LivingEntity caster, SpellStats stats,
                         SpellContext context, SpellResolver resolver) {
        if (!(world instanceof ServerLevel server) || !isEnabled()) return;
        var frame = CastContext.of(context, hit, null);
        if (frame.caster() == null || !frame.caster().isAlive()) return;
        var mana = TriggerMana.of(frame);
        CastContexts.bind(context, frame);
        frame = frame.withAccount(mana.account());
        var spell = SpellRegistry.getSpell(definition.spellId());
        var resolution = new Resolution(server, frame, spell, definition, stats);
        if (!permitted(frame.caster(), resolution.level(), GlyphAccessEvent.Action.RESOLVE)) return;
        boolean applied = CastContexts.scoped(frame, () -> nativeSelf()?apply(resolution,hit)
                :mana.triggerAmount(definition.adapter().manaCost(spell,resolution.level(),resolution.caster()), () -> apply(resolution, hit)));
        boolean nativeWindAction=dev.ironsnouveau.compat.wind.WindManualCatalog.owns(definition.spellId())
                &&!java.util.Set.of("tornado","almighty_push").contains(definition.spellId().getPath());
        if (applied&&!nativeSelf()&&!nativeWindAction) spell.getCastFinishSound().ifPresent(sound -> server.playSound(null,
                hit.getLocation().x, hit.getLocation().y, hit.getLocation().z, sound, SoundSource.PLAYERS, .7f, 1f));
    }
    private boolean apply(Resolution resolution, HitResult hit) {
        var server = resolution.world(); var caster = resolution.caster(); var stats = resolution.stats();
        if (definition.adapter() instanceof dev.ironsnouveau.api.LocationSpellAdapter location) return location.applyAt(resolution, hit);
        boolean applied = false;
        for (var target : Targeting.select(server, caster, hit, AugmentScaling.radius(stats.getAoeMultiplier()), definition.harmful())) {
            var selected = resolution.withTarget(new net.minecraft.world.phys.EntityHitResult(target));
            if (CastContexts.scoped(selected.context(), () -> definition.adapter().apply(selected, target))) {
                applied = true;
                server.sendParticles(definition.harmful() ? ParticleTypes.ENCHANT : ParticleTypes.HAPPY_VILLAGER,
                        target.getX(), target.getY() + target.getBbHeight() * .5, target.getZ(), 8, .25, .35, .25, .02);
            }
        }
        return applied;
    }
}
