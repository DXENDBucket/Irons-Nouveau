package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.GlyphAccessEvent;
import dev.ironsnouveau.casting.TriggerMana;
import dev.ironsnouveau.platform.Locations;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import java.util.UUID;

/** Only Ars-created familiars opt into the captured Conflux resource account. */
public final class AutoMagnetBilling {
    private static final String KEY = "irons_nouveau_auto_magnet";
    private static final net.minecraft.resources.ResourceLocation SPELL = Locations.id("apprenticecodex:auto_magnet");
    private static final net.minecraft.resources.ResourceLocation GLYPH = Locations.id("irons_nouveau:glyph_native/apprenticecodex/auto_magnet");

    public interface Access { AutoMagnetBilling ironsNouveau$billing(); }
    private UUID binding;
    private TriggerMana mana;

    public static void clear(ServerPlayer actor) { actor.getPersistentData().remove(KEY); }
    public static boolean managed(LivingEntity actor) { return actor.getPersistentData().contains(KEY); }
    public static void bind(ServerPlayer actor, Access familiar, TriggerMana account, int level) {
        var tag = new CompoundTag();
        var token = UUID.randomUUID();
        tag.putUUID("binding", token);
        tag.putUUID("payer", account.caster().getUUID());
        tag.putInt("level", level);
        actor.getPersistentData().put(KEY, tag);
        familiar.ironsNouveau$billing().binding = token;
        familiar.ironsNouveau$billing().mana = account;
    }

    public boolean pay(LivingEntity recipient, double rawCost) {
        if (!(recipient.level() instanceof ServerLevel world)) return false;
        var tag = recipient.getPersistentData().getCompound(KEY);
        if (!tag.hasUUID("binding") || !tag.hasUUID("payer")) return false;
        if (!(world.getEntity(tag.getUUID("payer")) instanceof LivingEntity payer) || !payer.isAlive()) return false;
        if (mana == null || mana.caster() != payer || !tag.getUUID("binding").equals(binding)) {
            // Native familiars are transient. After reload/recreation, restore the ordinary configured account.
            binding = tag.getUUID("binding");
            mana = TriggerMana.of(null, payer);
        }
        if (!GlyphAccessEvent.allowed(payer, GLYPH, SPELL, Math.max(1, tag.getInt("level")), GlyphAccessEvent.Action.RESOLVE)) return false;
        return mana.triggerAmount((int) Math.min(Integer.MAX_VALUE, Math.ceil(Math.max(0, rawCost))), () -> true);
    }
}
