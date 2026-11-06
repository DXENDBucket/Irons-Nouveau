package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.AlchemyProjectileState;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.*;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
/** Tick is declared here, rather than on the optional subclass that inherits it. */
@Mixin(ThrowableProjectile.class)
public abstract class AlchemyThrowableTickMixin extends Projectile {
    protected AlchemyThrowableTickMixin(EntityType<? extends Projectile> type,Level world){super(type,world);}
    @WrapMethod(method="tick")
    private void ironsNouveau$motion(Operation<Void> original) {
        if(level().isClientSide||!((Object)this instanceof AlchemyProjectileState state)||state.ironsNouveau$session()==null){original.call();return;}
        if(state.ironsNouveau$arsDriven()){super.tick();return;}
        if(!state.ironsNouveau$session().activate(()->{state.ironsNouveau$alchemy().run(()->original.call());return true;}))discard();
    }
}
