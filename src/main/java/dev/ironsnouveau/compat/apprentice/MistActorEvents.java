package dev.ironsnouveau.compat.apprentice;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
@EventBusSubscriber(modid="irons_nouveau")
public final class MistActorEvents {
    @SubscribeEvent public static void tick(EntityTickEvent.Pre event) {
        if(event.getEntity() instanceof net.minecraft.world.entity.LivingEntity actor) MistActors.tick(actor);
    }
}
