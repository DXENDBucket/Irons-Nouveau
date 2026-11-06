package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ThrownPotion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
@Mixin(ThrownPotion.class)
public abstract class AlchemyThrownPotionMixin {
    @WrapMethod(method="onHit")
    private void ironsNouveau$impact(HitResult hit,Operation<Void> original) {
        if(!((Object)this instanceof AlchemyProjectileState state)||state.ironsNouveau$alchemy()==null){original.call(hit);return;}
        state.ironsNouveau$alchemy().hit((Entity)(Object)this,hit,()->original.call(hit));
    }
    @WrapOperation(method="makeAreaOfEffectCloud",at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean ironsNouveau$cloud(Level world,Entity cloud,Operation<Boolean> original) {
        boolean spawned=original.call(world,cloud);
        if(spawned&&(Object)this instanceof AlchemyProjectileState state&&state.ironsNouveau$alchemy()!=null)AlchemyBinding.cloud(cloud);
        return spawned;
    }
}
