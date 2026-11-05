package dev.ironsnouveau.compat.apprentice;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import io.redspace.ironsspellbooks.registries.MobEffectRegistry;
import net.minecraft.world.entity.LivingEntity;
public final class HolyPlatform {
 public static boolean marked(LivingEntity entity){return entity.hasEffect(EffectRegistry.SACRED_SIGN.get())||entity.hasEffect(MobEffectRegistry.GUIDING_BOLT.get());}
 private HolyPlatform(){}
}
