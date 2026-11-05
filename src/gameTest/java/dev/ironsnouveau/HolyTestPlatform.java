package dev.ironsnouveau;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicInteger;
import com.mojang.authlib.GameProfile;
public final class HolyTestPlatform {
 public static ServerPlayer player(GameTestHelper h,AtomicInteger packets){
  var profile=new GameProfile(UUID.randomUUID(),"HolyStudent");
  var cookie=net.minecraft.server.network.CommonListenerCookie.createInitial(profile,false);
  var player=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),profile,cookie.clientInformation());
  var connection=new Connection(PacketFlow.SERVERBOUND);new io.netty.channel.embedded.EmbeddedChannel(connection);
  player.connection=new ServerGamePacketListenerImpl(h.getLevel().getServer(),connection,player,cookie){
   public void send(net.minecraft.network.protocol.Packet<?> packet){packets.incrementAndGet();}
   public void send(net.minecraft.network.protocol.Packet<?> packet,net.minecraft.network.PacketSendListener listener){packets.incrementAndGet();}
  };
  player.setPos(h.absoluteVec(new net.minecraft.world.phys.Vec3(2,3,2)));player.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);return player;
 }
 public static void mark(net.minecraft.world.entity.LivingEntity entity){entity.addEffect(new net.minecraft.world.effect.MobEffectInstance(jp.aquafactory.apprenticecodex.registry.EffectRegistry.SACRED_SIGN,300));}
}
