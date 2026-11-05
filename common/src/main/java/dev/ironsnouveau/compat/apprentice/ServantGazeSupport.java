package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.casting.EffectResources;
import dev.arsconflux.api.damage.SpellPower;
import net.minecraft.world.entity.*;
public final class ServantGazeSupport {
    private static final net.minecraft.resources.ResourceLocation ID=dev.ironsnouveau.platform.Locations.id("apprenticecodex:servant_gaze");
    public static boolean managed(Entity entity){return EffectResources.managed(entity,ID);}
    public static LivingEntity damageOwner(Entity entity,LivingEntity fallback){
        var profile=SpellPower.profile(entity);
        return profile!=null && profile.damageOwner()!=null?profile.damageOwner():fallback;
    }
    private ServantGazeSupport(){}
}
