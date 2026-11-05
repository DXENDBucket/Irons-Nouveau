package dev.ironsnouveau.mixin;

import dev.ironsnouveau.compat.apprentice.BloodBrandBinding;
import jp.aquafactory.apprenticecodex.spell.bloodbrand.BloodBrandState;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.bloodbrand.BloodBrandState", remap=false)
public abstract class ApprenticeBloodBrandSnapshotMixin implements BloodBrandBinding.State {
    @Unique private BloodBrandBinding.Snapshot ironsNouveau$snapshot;
    public BloodBrandBinding.Snapshot ironsNouveau$snapshot() { return ironsNouveau$snapshot; }
    public void ironsNouveau$snapshot(BloodBrandBinding.Snapshot value) { ironsNouveau$snapshot = value; }
    @Inject(method="<init>", at=@At("RETURN"))
    private void ironsNouveau$capture(CallbackInfo ci) { ironsNouveau$snapshot = BloodBrandBinding.current(); }
    @Inject(method="save", at=@At("RETURN"))
    private void ironsNouveau$save(CallbackInfoReturnable<CompoundTag> cir) {
        BloodBrandBinding.save(this, cir.getReturnValue());
    }
    @Inject(method="load", at=@At("RETURN"))
    private static void ironsNouveau$load(CompoundTag tag, CallbackInfoReturnable<BloodBrandState> cir) {
        BloodBrandBinding.load((BloodBrandBinding.State)(Object)cir.getReturnValue(), tag);
    }
}
