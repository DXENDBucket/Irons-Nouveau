package dev.ironsnouveau.client;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.client.event.RenderLivingEvent;
@Mod.EventBusSubscriber(modid="irons_nouveau", value=Dist.CLIENT)
public final class MistActorVisualEvents {
    @SubscribeEvent public static void render(RenderLivingEvent.Pre<?,?> event) {
        if(dev.ironsnouveau.compat.apprentice.MistActors.active(event.getEntity())) event.setCanceled(true);
    }
}
