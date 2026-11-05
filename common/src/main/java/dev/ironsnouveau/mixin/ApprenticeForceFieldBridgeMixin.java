package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.compat.apprentice.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.forcefield.ForceFieldDefenseEvent",remap=false)
public abstract class ApprenticeForceFieldBridgeMixin {
    @WrapOperation(method="getActiveForceField",at=@At(value="INVOKE",target="Lio/redspace/ironsspellbooks/api/magic/MagicData;getPlayerMagicData(Lnet/minecraft/world/entity/LivingEntity;)Lio/redspace/ironsspellbooks/api/magic/MagicData;"),remap=false)
    private static MagicData ironsNouveau$data(LivingEntity actor,Operation<MagicData> original) {
        var defense=HolyDefenses.get(actor,HolyDefenseAdapter.Kind.FIELD); return defense==null?original.call(actor):defense.data();
    }
    @WrapMethod(method="drainManaOnIntercept",remap=false)
    private static void ironsNouveau$pay(LivingEntity actor,@Coerce Object nativeField,Operation<Void> original) {
        var defense=HolyDefenses.get(actor,HolyDefenseAdapter.Kind.FIELD);
        if (defense==null) {
            var current=HolyDefenses.current();
            if (current!=null && current.actor()==actor && current.kind()==HolyDefenseAdapter.Kind.FIELD) return;
            original.call(actor,nativeField);
        } else defense.interceptPayment();
    }
    @WrapMethod(method="neutralizeProjectile(Lnet/minecraft/world/entity/LivingEntity;Ljp/aquafactory/apprenticecodex/spell/forcefield/ForceFieldDefenseEvent$ActiveForceField;Lnet/minecraft/world/entity/projectile/Projectile;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/entity/Entity;Z)Z",remap=false)
    private static boolean ironsNouveau$stopInterceptions(LivingEntity actor,@Coerce Object field,net.minecraft.world.entity.projectile.Projectile projectile,net.minecraft.world.phys.Vec3 point,net.minecraft.world.entity.Entity attacker,boolean respond,Operation<Boolean> original) {
        var current=HolyDefenses.current();
        if (current!=null && current.kind()==HolyDefenseAdapter.Kind.FIELD && current.actor()==actor && !current.active()) return false;
        return original.call(actor,field,projectile,point,attacker,respond);
    }
}
