package dev.ironsnouveau.platform;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.LivingEntity;
import io.redspace.ironsspellbooks.api.registry.AttributeRegistry;
public final class ApprenticeBoundItems {
 private static final String KEY="irons_nouveau_bound_bow";
 public static float summonDamage(LivingEntity caster){return (float)caster.getAttributeValue(AttributeRegistry.SUMMON_DAMAGE.get());}
 public static void mark(ItemStack stack){stack.getOrCreateTag().putBoolean(KEY,true);}
 public static boolean managed(ItemStack stack){return stack.hasTag()&&stack.getTag().getBoolean(KEY);}
 private ApprenticeBoundItems(){}
}
