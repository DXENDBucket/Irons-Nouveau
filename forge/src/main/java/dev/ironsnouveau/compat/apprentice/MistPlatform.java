package dev.ironsnouveau.compat.apprentice;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffectInstance;
public final class MistPlatform {
    public static boolean active(LivingEntity actor) { return actor.hasEffect(EffectRegistry.MIST_FORM.get()); }
    public static boolean apply(LivingEntity actor, LivingEntity caster, int duration) {
        return actor.addEffect(new MobEffectInstance(EffectRegistry.MIST_FORM.get(), duration, 0, false, false, true), caster);
    }
}
