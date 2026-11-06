package dev.ironsnouveau.compat.apprentice;

import jp.aquafactory.apprenticecodex.item.flask.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** A prepared native dose; commit only after a projectile is accepted by the world. */
public record FlaskDose(LivingEntity caster,InteractionHand hand,ItemStack flask,ItemStack stored,
                        ItemStack potion,ItemStack remainder,int before) {
    public static FlaskDose prepare(LivingEntity caster,int amplifier) {
        for(var hand:InteractionHand.values()) {
            var flask=caster.getItemInHand(hand);
            if(!(flask.getItem() instanceof AlchemistsFlask)||!AbstractPotionFlaskItem.canExtractOneDose(flask))continue;
            var stored=AbstractPotionFlaskItem.getStoredItem(flask);
            var potion=AbstractPotionFlaskItem.createExtractedPotionForThrow(flask,stored,amplifier);
            if(potion.isEmpty())continue;
            var remainder=AbstractPotionFlaskItem.copyAfterExtractingDoses(flask,AbstractPotionFlaskItem.getStoredDoseConsumptionCount(flask));
            if(!remainder.isEmpty())return new FlaskDose(caster,hand,flask,stored,potion,remainder,AbstractPotionFlaskItem.getStoredDoseCount(flask));
        }
        return null;
    }
    public boolean commit() {
        if(caster.getItemInHand(hand)!=flask||AbstractPotionFlaskItem.getStoredDoseCount(flask)!=before
                ||!AbstractPotionFlaskItem.matchesStoredItem(flask,stored))return false;
        caster.setItemInHand(hand,remainder);
        return true;
    }
}
