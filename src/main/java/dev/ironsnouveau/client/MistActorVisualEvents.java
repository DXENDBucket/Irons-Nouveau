package dev.ironsnouveau.client;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLivingEvent;
@EventBusSubscriber(modid="irons_nouveau", value=Dist.CLIENT)
public final class MistActorVisualEvents {
    @SubscribeEvent public static void render(RenderLivingEvent.Pre<?,?> event) {
        if(dev.ironsnouveau.compat.apprentice.MistActors.active(event.getEntity())) event.setCanceled(true);
    }
}
