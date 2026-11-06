package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.casting.CastSession;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets={"jp.aquafactory.apprenticecodex.spell.compoundphial.CompoundPhialProjectileEntity","jp.aquafactory.apprenticecodex.spell.extract.ExtractPotionProjectileEntity"},remap=false)
public abstract class ApprenticeAlchemyStateMixin implements AlchemyProjectileState {
    @Unique private AlchemyBinding ironsNouveau$binding;
    @Unique private boolean ironsNouveau$driven;
    public AlchemyBinding ironsNouveau$alchemy(){return ironsNouveau$binding;}
    public void ironsNouveau$alchemy(AlchemyBinding value){ironsNouveau$binding=value;}
    public CastSession ironsNouveau$session(){return ironsNouveau$binding==null?null:ironsNouveau$binding.session;}
    public void ironsNouveau$session(CastSession value){if(ironsNouveau$binding!=null)ironsNouveau$binding.session=value;}
    public boolean ironsNouveau$arsDriven(){return ironsNouveau$driven;}
    public void ironsNouveau$arsDriven(boolean value){ironsNouveau$driven=value;}
}
