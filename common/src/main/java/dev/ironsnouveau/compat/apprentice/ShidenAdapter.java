package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.ApprenticeShidenAccess;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.execution.*;
import dev.arsconflux.api.school.*;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.shiden.ShidenKatanaEntity;
import net.minecraft.world.phys.HitResult;

public final class ShidenAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null) return false;
        var frame = ctx.withTarget(hit).context().withExecutor(anchor.entity());
        var schools = SchoolDamage.current();
        var plan = new CastPlan(ctx.definition().glyphId(), ctx.definition().spellId(), ctx.level(), (float)ctx.power(), new CastModifiers(0, 1), 16);
        var driver = new CastExecution() {
            private ShidenKatanaEntity blade;
            private boolean slashed;
            public java.util.List<ExecutionClaim> claims(CastSession session) {
                return anchor.entity() == null ? java.util.List.of() : java.util.List.of(ExecutionClaim.action(anchor.entity()));
            }
            public boolean start(CastSession session) {
                blade = new ShidenKatanaEntity(EntityRegistry.SHIDEN_KATANA.get(), ctx.world(), ctx.damageOwner());
                var access = (ApprenticeShidenAccess)ctx.spell();
                blade.setDamage(access.ironsNouveau$damage(ctx.level(), ctx.caster()));
                blade.setBlockPenetrationDamageMultiplier(access.ironsNouveau$penetration(ctx.level()));
                blade.setCombatOwnerUuid(ctx.damageOwner().getUUID());
                ((AnchoredWeaponState)blade).ironsNouveau$anchor(anchor);
                ApprenticeAnchors.place(blade, anchor.sample().origin(), anchor.sample().direction());
                blade.setOldPosAndRot();
                NativeSpellDamage.bind(blade, frame);
                if (!EffectResources.spawnOnce(ctx, blade, 17)) return false;
                blade.setStandby();
                return true;
            }
            public boolean tick(CastSession session) {
                if (blade.isRemoved() || !anchor.valid(ctx.world(), frame)) return true;
                if (!slashed) {
                    slashed = true;
                    SpellPower.during(frame, schools, () -> NativeSpellDamage.during(frame, schools, () -> {blade.slash(ctx.world()); return true;}));
                }
                return false;
            }
            public void close(CastSession session, CastSession.EndReason reason) {if (blade != null) blade.releaseWeapon();}
        };
        // BridgeGlyph reserves startup once; the session only charges explicit later activations.
        return CastSessions.start(new CastSession(ctx.world(), frame, plan, () -> {
            var pose = anchor.sample();return new CastAim(pose.origin(), pose.direction(), anchor.entity() == null ? null : anchor.entity().getUUID());
        }, driver, ignored -> {}).billing(TriggerMana.of(frame), true));
    }
}
