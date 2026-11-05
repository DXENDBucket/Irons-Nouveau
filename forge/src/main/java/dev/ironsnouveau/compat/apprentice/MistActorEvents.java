package dev.ironsnouveau.compat.apprentice;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
@Mod.EventBusSubscriber(modid="irons_nouveau")
public final class MistActorEvents {
    @SubscribeEvent public static void tick(LivingEvent.LivingTickEvent event) { MistActors.tick(event.getEntity()); }
}
