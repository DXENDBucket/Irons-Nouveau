package dev.ironsnouveau.platform;
import dev.ironsnouveau.bridge.Resolution;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.compat.malum.MalumStaffChargeBridge;
import net.minecraft.server.level.ServerPlayer;
/** Only the installed native bridge may access Malum attachment types. */
public final class ApprenticeSoulRecovery {
    public static boolean apply(Resolution ctx,ServerPlayer player,MagicData data) {
        if(!MalumStaffChargeBridge.needsRecovery(player))return false;
        ctx.spell().onCast(ctx.world(),ctx.level(),player,CastSource.NONE,data);
        return !MalumStaffChargeBridge.needsRecovery(player);
    }
    private ApprenticeSoulRecovery(){}
}
