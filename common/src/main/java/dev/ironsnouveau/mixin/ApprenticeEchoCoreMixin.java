package dev.ironsnouveau.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import dev.ironsnouveau.casting.CastSession;
import dev.ironsnouveau.compat.apprentice.*;
import jp.aquafactory.apprenticecodex.spell.echoarrow.EchoArrowEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.At;

@Pseudo @Mixin(targets = "jp.aquafactory.apprenticecodex.spell.echoarrow.EchoArrowCoreEntity", remap = false)
public abstract class ApprenticeEchoCoreMixin implements EchoCoreState {
    @Unique private CastSession ironsNouveau$session;
    public CastSession ironsNouveau$session() { return ironsNouveau$session; }
    public void ironsNouveau$session(CastSession value) { ironsNouveau$session = value; }
    @WrapMethod(method = {"tick", "m_8119_"}, remap = false)
    private void ironsNouveau$tick(Operation<Void> original) {
        var session = ironsNouveau$session;
        var self = (Entity) (Object) this;
        if (session == null || self.level().isClientSide) { original.call(); return; }
        if (!session.active() || !session.permitted()) { self.discard(); return; }
        EchoArrowExecution.run(session, self, () -> original.call());
    }
    // Mapped Minecraft call inside a native method: remap this invocation even though the class is optional.
    @WrapOperation(method = "fireArrow", at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerLevel;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z", remap = true), remap = false)
    private boolean ironsNouveau$child(ServerLevel world, Entity entity, Operation<Boolean> original) {
        boolean spawned = original.call(world, entity);
        if (spawned && ironsNouveau$session != null && entity instanceof EchoArrowEntity arrow
                && ironsNouveau$session.execution() instanceof EchoArrowExecution execution)
            execution.attach(arrow, ironsNouveau$session);
        return spawned;
    }
}
