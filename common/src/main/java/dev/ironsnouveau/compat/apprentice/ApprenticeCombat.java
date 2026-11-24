package dev.ironsnouveau.compat.apprentice;

import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import jp.aquafactory.apprenticecodex.utility.CombatTools.KnockbackTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

public final class ApprenticeCombat {
    private static final MethodHandle APPLY_SPELL_DAMAGE = findSpellDamage();

    private ApprenticeCombat() {}

    public static boolean applyDamage(Entity target, float amount, DamageSource source, AbstractSpell spell) {
        if (APPLY_SPELL_DAMAGE == null) {
            return CombatTools.applyDamage(target, amount, source, spell.getSchoolType(), KnockbackTypes.DEFAULT);
        }
        try {
            return (boolean) APPLY_SPELL_DAMAGE.invokeExact(target, amount, source, spell, KnockbackTypes.DEFAULT);
        } catch (RuntimeException | Error failure) {
            throw failure;
        } catch (Throwable failure) {
            throw new IllegalStateException("Could not call Apprentice's Codex spell damage", failure);
        }
    }

    private static MethodHandle findSpellDamage() {
        try {
            // Apprentice 1.0.1.1 passes the spell identity to its combat hooks.
            return MethodHandles.publicLookup().findStatic(CombatTools.class, "applySpellDamage",
                    MethodType.methodType(boolean.class, Entity.class, float.class, DamageSource.class,
                            AbstractSpell.class, KnockbackTypes.class));
        } catch (NoSuchMethodException olderVersion) {
            return null;
        } catch (IllegalAccessException failure) {
            throw new ExceptionInInitializerError(failure);
        }
    }
}
