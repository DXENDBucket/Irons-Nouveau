package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.events.CounterSpellEvent;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.mysticshield.MysticShieldDefenseEvent",remap=false)
public abstract class ApprenticeMysticBridgeMixin {
    @WrapOperation(method="getActiveMysticShield",at=@At(value="INVOKE",target="Lio/redspace/ironsspellbooks/api/magic/MagicData;getPlayerMagicData(Lnet/minecraft/world/entity/LivingEntity;)Lio/redspace/ironsspellbooks/api/magic/MagicData;"),remap=false)
    private static MagicData ironsNouveau$data(LivingEntity actor,Operation<MagicData> original) {
        var defense=HolyDefenses.get(actor,HolyDefenseAdapter.Kind.MYSTIC); return defense==null?original.call(actor):defense.data();
    }
    @WrapMethod(method="interruptByCounterspell",remap=false)
    private static boolean ironsNouveau$interrupt(LivingEntity actor,Operation<Boolean> original) {
        boolean result=original.call(actor); var defense=HolyDefenses.get(actor,HolyDefenseAdapter.Kind.MYSTIC);
        if (result && defense!=null) defense.counterspell(); return result;
    }
    @Inject(method="onCounterSpell",at=@At("RETURN"),remap=false)
    private static void ironsNouveau$fieldCounter(CounterSpellEvent event,CallbackInfo ci) {
        if (!event.isCanceled() && event.target instanceof LivingEntity actor) {
            var defense=HolyDefenses.get(actor,HolyDefenseAdapter.Kind.FIELD); if (defense!=null) defense.counterspell();
        }
    }
}
