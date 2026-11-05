package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

/** The recipient's generated offhand mirror and native anchor hotkey remain authoritative. */
public final class AnchorBlinkAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor = ApprenticeAnchors.beneficial(ctx, hit);
        if (anchor == null || !(anchor.entity() instanceof ServerPlayer actor) || actor.isPassenger()) return false;
        var data = new MagicData();
        if (!ctx.spell().checkPreCastConditions(ctx.world(), ctx.level(), actor, data)) return false;
        var access=(dev.ironsnouveau.mixin.ApprenticeAnchorAccess)ctx.spell();
        var forward=anchor.sample().direction().normalize();
        var dagger=new jp.aquafactory.apprenticecodex.spell.anchorblink.AnchorBlinkDaggerEntity(
                jp.aquafactory.apprenticecodex.registry.EntityRegistry.ANCHOR_BLINK_DAGGER.get(),ctx.world(),actor);
        dagger.setDamage(access.ironsNouveau$damage(ctx.level(),ctx.caster()));
        dagger.setMaximumRange(access.ironsNouveau$range(ctx.level(),ctx.caster()));
        dagger.setPos(actor.getEyePosition().add(forward.scale(.4)).add(0,-.18,0));
        dagger.shoot(forward.x,forward.y,forward.z,access.ironsNouveau$speed(),0);
        if(!EffectResources.spawnOnce(ctx.withExecutor(actor),dagger,300))return false;
        jp.aquafactory.apprenticecodex.spell.edgedancer.EdgeDancerManager.deactivate(actor,true);
        return true;
    }
}
