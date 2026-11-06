package dev.ironsnouveau.client;
import dev.ironsnouveau.network.LensStatePayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import java.lang.ref.WeakReference;
import java.util.UUID;
/** Only extends the native smart-culling controller; it never pretends the player is casting in Iron. */
public final class LensClientState {
    private static WeakReference<ClientLevel> world=new WeakReference<>(null);
    private static UUID token;
    private static long expires;
    private static int viewerId;
    public static void accept(LensStatePayload packet) {
        var mc=Minecraft.getInstance();
        if(mc.level==null||mc.player==null||mc.player.getId()!=packet.entityId()||!mc.level.dimension().location().equals(packet.dimension()))return;
        if(packet.remaining()<=0){if(packet.token().equals(token)){expires=0;token=null;world.clear();}return;}
        token=packet.token();viewerId=packet.entityId();world=new WeakReference<>(mc.level);expires=mc.level.getGameTime()+packet.remaining();
    }
    public static boolean active(Player viewer) {
        var mc=Minecraft.getInstance();var level=world.get();
        if(level==null||level!=mc.level||viewer!=mc.player||viewer.getId()!=viewerId||!viewer.isAlive()) {world.clear();expires=0;token=null;return false;}
        return token!=null&&level.getGameTime()<expires;
    }
    private LensClientState(){}
}
