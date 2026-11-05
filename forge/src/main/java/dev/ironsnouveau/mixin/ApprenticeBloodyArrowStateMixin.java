package dev.ironsnouveau.mixin;
import dev.ironsnouveau.casting.CastSession;
import dev.ironsnouveau.compat.apprentice.BloodyArrowState;
import net.minecraft.network.syncher.*;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.bloodyarrow.BloodyArrowEntity",remap=false)
public abstract class ApprenticeBloodyArrowStateMixin implements BloodyArrowState {
    @Unique private CastSession ironsNouveau$session;
    @Unique private static final EntityDataAccessor<Boolean> ironsNouveau$driven=SynchedEntityData.defineId(
            jp.aquafactory.apprenticecodex.spell.bloodyarrow.BloodyArrowEntity.class,EntityDataSerializers.BOOLEAN);
    @Inject(method={"defineSynchedData","m_8097_"},at=@At("TAIL"),remap=false)
    private void ironsNouveau$data(CallbackInfo ci){
        ((Entity)(Object)this).getEntityData().define(ironsNouveau$driven,false);
    }
    @Override public CastSession ironsNouveau$session(){return ironsNouveau$session;}
    @Override public void ironsNouveau$session(CastSession value){ironsNouveau$session=value;}
    @Override public boolean ironsNouveau$arsDriven(){return ((Entity)(Object)this).getEntityData().get(ironsNouveau$driven);}
    @Override public void ironsNouveau$arsDriven(boolean value){((Entity)(Object)this).getEntityData().set(ironsNouveau$driven,value);}
}
