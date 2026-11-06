package dev.ironsnouveau.network;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import java.util.UUID;
public record LensStatePayload(UUID token,int entityId,ResourceLocation dimension,int remaining) implements CustomPacketPayload {
    public static final Type<LensStatePayload> TYPE=new Type<>(dev.ironsnouveau.platform.Locations.id("irons_nouveau:lens_state"));
    public static final StreamCodec<RegistryFriendlyByteBuf,LensStatePayload> CODEC=StreamCodec.of(
            (b,p)->{b.writeUUID(p.token);b.writeVarInt(p.entityId);b.writeResourceLocation(p.dimension);b.writeVarInt(p.remaining);},
            b->new LensStatePayload(b.readUUID(),b.readVarInt(),b.readResourceLocation(),b.readVarInt()));
    public Type<LensStatePayload> type(){return TYPE;}
    public static void register(RegisterPayloadHandlersEvent event){event.registrar("1").playToClient(TYPE,CODEC,(p,c)->{
        if(FMLEnvironment.dist==Dist.CLIENT)c.enqueueWork(()->dev.ironsnouveau.client.LensClientState.accept(p));
    });}
}
