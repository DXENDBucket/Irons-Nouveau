package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.ironsnouveau.compat.apprentice.*;
import net.minecraft.server.level.ServerLevel;
import org.spongepowered.asm.mixin.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.phalanxcharge.PhalanxWeaponryEntity",remap=false)
public abstract class ApprenticePhalanxMixin implements NativePhalanxState {
    @Unique private HolyDefenseExecution ironsNouveau$defense;
    public HolyDefenseExecution ironsNouveau$defense() { return ironsNouveau$defense; }
    public void ironsNouveau$defense(HolyDefenseExecution value) { ironsNouveau$defense=value; }
    @WrapMethod(method="tickOnServer",remap=false)
    private void ironsNouveau$tick(ServerLevel world,Operation<Void> original) {
        var defense=ironsNouveau$defense;
        if (defense==null) original.call(world); else defense.weaponTick(() -> { original.call(world); return true; });
    }
}
