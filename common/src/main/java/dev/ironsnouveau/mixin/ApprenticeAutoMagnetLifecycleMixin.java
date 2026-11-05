package dev.ironsnouveau.mixin;

import dev.ironsnouveau.compat.apprentice.AutoMagnetBilling;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.automagnet.AutoMagnetFamiliarManager", remap = false)
public abstract class ApprenticeAutoMagnetLifecycleMixin {
    // Do not target maintainActive/removeOnlyEntity: native reload and dimension recreation preserve billing.
    @Inject(method = "activate(Lnet/minecraft/server/level/ServerPlayer;DDLjp/aquafactory/apprenticecodex/spell/automagnet/AutoMagnetCollectionMode;)V", at = @At("HEAD"))
    private static void ironsNouveau$activate(ServerPlayer actor, double range, double cost,
            @org.spongepowered.asm.mixin.injection.Coerce Object mode, CallbackInfo ci) {
        AutoMagnetBilling.clear(actor);
    }
    @Inject(method = "deactivate", at = @At("HEAD"))
    private static void ironsNouveau$deactivate(ServerPlayer actor, CallbackInfo ci) {
        AutoMagnetBilling.clear(actor);
    }
}
