package dev.ironsnouveau.compat.apprentice;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.LivingEntity;
/** No optional native class references here: the common cooldown provider also runs without Codex. */
public final class EquipmentCooldowns {
 public static final String KEY="irons_nouveau_edge_dancer";
 public static boolean edge(AbstractSpell spell){return spell.getSpellId().equals("apprenticecodex:edge_dancer");}
 public static boolean managed(AbstractSpell spell,LivingEntity actor){return edge(spell)&&actor.getPersistentData().getBoolean(KEY);}
 private EquipmentCooldowns(){}
}
