package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.event.entity.living.LivingShieldBlockEvent;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.phalanxcharge.PhalanxGuardSuccessFlashEvent",remap=false)
public abstract class ApprenticePhalanxFlashMixin {
    @Inject(method="onShieldBlock",at=@At("RETURN"),remap=false)
    private static void ironsNouveau$npc(LivingShieldBlockEvent event,CallbackInfo ci) {
        if (event.getEntity() instanceof Player || event.getEntity().level().isClientSide || event.getBlockedDamage()<=0) return;
        var defense=HolyDefenses.get(event.getEntity(),HolyDefenseAdapter.Kind.PHALANX); if (defense!=null) defense.flash();
    }
}
