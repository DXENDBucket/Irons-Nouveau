package dev.ironsnouveau.mixin;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.phalanxcharge.PhalanxStanceGuardEvent",remap=false)
public interface ApprenticePhalanxGuardAccess {
    @Invoker(value="createVirtualShield",remap=false) static ItemStack ironsNouveau$shield() { throw new AssertionError(); }
    @Invoker(value="isVirtualShield",remap=false) static boolean ironsNouveau$isVirtual(ItemStack stack) { throw new AssertionError(); }
}
