package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.mysticshield.MysticShieldProjectileEntity",remap=false)
public abstract class ApprenticeDefenseProjectileMixin {
    @Unique private LivingEntity ironsNouveau$emitter;
    @Inject(method="<init>(Lnet/minecraft/world/entity/EntityType;Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/LivingEntity;)V",at=@At("RETURN"),remap=false)
    private void ironsNouveau$owner(EntityType<?> type,Level world,LivingEntity actor,CallbackInfo ci) {
        var defense=HolyDefenses.current(); if (defense==null || defense.kind()!=HolyDefenseAdapter.Kind.MYSTIC) return;
        ironsNouveau$emitter=actor; ((Projectile)(Object)this).setOwner(defense.resolution().damageOwner());
    }
    @WrapMethod(method={"canHitEntity","m_5603_"},remap=false)
    private boolean ironsNouveau$emitter(Entity target,Operation<Boolean> original) { return target!=ironsNouveau$emitter && original.call(target); }
}
