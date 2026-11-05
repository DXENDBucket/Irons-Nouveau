package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeDivineAccess;
import dev.ironsnouveau.platform.Effects;
import jp.aquafactory.apprenticecodex.item.armor.ElementMaidenRobeItem;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.HitResult;

/** Native status owns school-power substitution and the four-colour particle lifecycle. */
public final class DivinePossessionAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || anchor.entity() == null) return false;
        var recipient = anchor.entity();
        for (var slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            if (!(recipient.getItemBySlot(slot).getItem() instanceof ElementMaidenRobeItem)) return false;
        }
        int ticks = EffectResources.ticks(((ApprenticeDivineAccess) ctx.spell())
                .ironsNouveau$duration(ctx.level(), ctx.caster()) * ctx.duration());
        return recipient.addEffect(Effects.create(() -> EffectRegistry.DIVINE_POSSESSION.get(), ticks, 0, false, false, true));
    }
}
