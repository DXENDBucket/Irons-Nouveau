package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.BoundArrowBilling;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.item.boundweapon.BoundBowItem",remap=false)
public abstract class ApprenticeBoundBowItemMixin {
 @WrapMethod(method={"use","m_7203_"},remap=false)
 private InteractionResultHolder<ItemStack> ironsNouveau$nock(Level world,Player player,InteractionHand hand,Operation<InteractionResultHolder<ItemStack>> original){return BoundArrowBilling.during(player.getItemInHand(hand),player,()->original.call(world,player,hand));}
 @WrapMethod(method={"releaseUsing","m_5551_"},remap=false)
 private void ironsNouveau$release(ItemStack stack,Level world,LivingEntity entity,int left,Operation<Void> original){
  if(!(entity instanceof Player player)){original.call(stack,world,entity,left);return;}
  BoundArrowBilling.during(stack,player,()->{original.call(stack,world,entity,left);return null;});
 }
 @Inject(method="canForgeArrow",at=@At("HEAD"),cancellable=true,remap=false)
 private static void ironsNouveau$available(Player player,CallbackInfoReturnable<Boolean> cir){if(BoundArrowBilling.current()!=null)cir.setReturnValue(BoundArrowBilling.canForge(player));}
 @Inject(method="consumeForgeArrowMana",at=@At("HEAD"),cancellable=true,remap=false)
 private static void ironsNouveau$pay(Player player,CallbackInfo ci){if(BoundArrowBilling.current()!=null){BoundArrowBilling.pay(player);ci.cancel();}}
 @WrapOperation(method={"releaseUsing","m_5551_"},at=@At(value="INVOKE",target="Lnet/minecraft/world/level/Level;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z",remap=true),remap=false)
 private boolean ironsNouveau$spawn(Level world,Entity arrow,Operation<Boolean> original){return BoundArrowBilling.maySpawn()&&original.call(world,arrow);}
}
