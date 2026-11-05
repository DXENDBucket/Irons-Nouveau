package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.*;
import io.redspace.ironsspellbooks.api.events.CounterSpellEvent;
import jp.aquafactory.apprenticecodex.item.curios.protectionspellsupporter.ProtectionSpellSupporter;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.phalanxcharge.PhalanxCounterSpellEvent",remap=false)
public abstract class ApprenticePhalanxCounterMixin {
    @WrapMethod(method="onCounterSpell",remap=false)
    private static void ironsNouveau$npc(CounterSpellEvent event,Operation<Void> original) {
        original.call(event);
        if (event.isCanceled() || !(event.target instanceof LivingEntity actor) || actor instanceof Player || event.caster==null) return;
        var defense=HolyDefenses.get(actor,HolyDefenseAdapter.Kind.PHALANX);
        if (defense==null || !ProtectionSpellSupporter.isEquippedBy(actor)) return;
        var front=defense.direction().multiply(1,0,1).normalize();
        var incoming=event.caster.getBoundingBox().getCenter().subtract(actor.getBoundingBox().getCenter()).multiply(1,0,1).normalize();
        if (event.caster!=actor && incoming.lengthSqr()>0 && front.dot(incoming)>=.25) { event.setCanceled(true); defense.flash(); }
    }
}
