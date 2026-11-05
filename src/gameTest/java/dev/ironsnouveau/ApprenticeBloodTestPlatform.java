package dev.ironsnouveau;
public final class ApprenticeBloodTestPlatform {
    public static jp.aquafactory.apprenticecodex.spell.bloodbrand.BloodBrandState brand(net.minecraft.world.entity.LivingEntity target) {
        return target.getExistingDataOrNull(jp.aquafactory.apprenticecodex.registry.AttachmentRegistry.BLOOD_BRAND_STATE);
    }
}
