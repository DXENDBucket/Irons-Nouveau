package dev.ironsnouveau.platform;
import net.minecraft.server.level.ServerPlayer;
import io.redspace.ironsspellbooks.api.spells.*;
import io.redspace.ironsspellbooks.network.casting.OnClientCastPacket;
public final class ApprenticeClientCast {
    public static void send(ServerPlayer player, AbstractSpell spell, int level) {
        var packet = new OnClientCastPacket(spell.getSpellId(), level, CastSource.NONE, spell.getEmptyCastData());
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player, packet);
    }
    private ApprenticeClientCast() {}
}
