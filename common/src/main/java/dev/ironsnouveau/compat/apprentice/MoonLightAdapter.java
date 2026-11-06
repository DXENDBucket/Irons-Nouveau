package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.execution.ExecutionClaim;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeMoonLightAccess;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.moonlight.*;
import jp.aquafactory.apprenticecodex.spell.AbstractSummonWeaponSpell;
import jp.aquafactory.apprenticecodex.item.multicastechostaff.MulticastEchoStaffAttackHandler;
import net.minecraft.world.phys.HitResult;
import java.util.List;

/** Native quickdraw and complete callback retain both close slash and advancing dimension cut. */
public final class MoonLightAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution raw, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(raw, hit);
        if (anchor == null) return false;
        var ctx = raw.withTarget(hit).withExecutor(anchor.entity());
        var scope = new MoonLightScope(ctx, anchor);
        var plan = new CastPlan(ctx.definition().glyphId(), ctx.definition().spellId(), ctx.level(), (float) ctx.power(), new CastModifiers(0, 1), 12);
        var execution = new CastExecution() {
            MoonLightKatanaEntity weapon;
            boolean released;
            public List<ExecutionClaim> claims(CastSession session) {
                return anchor.entity() == null ? List.of() : List.of(ExecutionClaim.action(anchor.entity()));
            }
            public boolean start(CastSession session) {
                weapon = new MoonLightKatanaEntity(EntityRegistry.MOON_LIGHT_KATANA.get(), ctx.world(), ctx.damageOwner());
                ((MoonLightState) weapon).ironsNouveau$moon(scope);
                weapon.setCombatOwnerUuid(ctx.damageOwner().getUUID());
                weapon.setDamage(((ApprenticeMoonLightAccess) ctx.spell()).ironsNouveau$damage(ctx.level(), ctx.caster()));
                ApprenticeAnchors.place(weapon, scope.standby(), scope.direction()); weapon.setOldPosAndRot();
                scope.bind(weapon, false);
                if (!EffectResources.spawnOnce(ctx, weapon, 30)) return false;
                MulticastEchoStaffAttackHandler.trackWeaponAttack(weapon);
                weapon.setStandby();
                return true;
            }
            public boolean tick(CastSession session) {
                if (weapon.isRemoved() || !anchor.valid(ctx.world(), ctx.context())) return true;
                if (!released) {
                    released = true;
                    ApprenticeAnchors.place(weapon, scope.standby(), scope.direction());
                    scope.nativeChildren(() -> CelestialOrigin.run(weapon, () -> {
                        var result = ((MoonLight) ctx.spell()).onCastCompleteWithWeapon(ctx.world(), ctx.level(), ctx.caster(), new MagicData(), false, weapon);
                        if (result == AbstractSummonWeaponSpell.CompleteCastTypes.RELEASE_WEAPON) weapon.releaseWeapon();
                    }));
                }
                return false;
            }
            public void close(CastSession session, CastSession.EndReason reason) { if (weapon != null) weapon.releaseWeapon(); }
        };
        return CastSessions.start(new CastSession(ctx.world(), ctx.context(), plan, () -> {
            var pose = anchor.sample(); return new CastAim(pose.origin(), pose.direction(), null);
        }, execution, ignored -> {}).billing(TriggerMana.of(ctx.context()), true));
    }
}
