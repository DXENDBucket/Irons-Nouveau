package dev.ironsnouveau.compat.apprentice;
import net.minecraft.world.entity.LivingEntity;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
public final class EnderPlatform {
 public static int charges(LivingEntity entity){var effect=entity.getEffect(EffectRegistry.ARCANE_CHARGE.get());return effect==null?0:effect.getAmplifier()+1;}
 public static void consumeCharges(LivingEntity entity){entity.removeEffect(EffectRegistry.ARCANE_CHARGE.get());}
 private EnderPlatform(){}
}
