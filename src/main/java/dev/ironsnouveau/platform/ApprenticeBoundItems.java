package dev.ironsnouveau.platform;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
public final class ApprenticeBoundItems {
 private static final String KEY="irons_nouveau_bound_bow";
 public static float summonDamage(LivingEntity caster){return (float)caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE);}
 public static void mark(ItemStack stack){net.minecraft.world.item.component.CustomData.update(net.minecraft.core.component.DataComponents.CUSTOM_DATA,stack,t->t.putBoolean(KEY,true));}
 public static boolean managed(ItemStack stack){return stack.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA,net.minecraft.world.item.component.CustomData.EMPTY).copyTag().getBoolean(KEY);}
 private ApprenticeBoundItems(){}
}
