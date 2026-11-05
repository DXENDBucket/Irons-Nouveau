package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticePermafrostAccess;
import dev.arsconflux.api.damage.NativeSpellDamage;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.PlacementHelper;
import jp.aquafactory.apprenticecodex.spell.totemofpermafrost.TotemOfPermafrostTotemEntity;
import net.minecraft.world.phys.HitResult;
public final class PermafrostAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx,HitResult hit){
        var target=IcePlacement.target(ctx,hit);if(target==null)return false;
        var placement=PlacementHelper.resolve(ctx.world(),target,TotemOfPermafrostTotemEntity::makePlacementAabb);
        if(placement.isEmpty())return false;var place=placement.get();
        if(!ctx.world().getEntitiesOfClass(TotemOfPermafrostTotemEntity.class,place.placementBox().inflate(.1)).isEmpty())return false;
        var spell=(ApprenticePermafrostAccess)ctx.spell();
        var totem=new TotemOfPermafrostTotemEntity(EntityRegistry.TOTEM_OF_PERMAFROST_TOTEM.get(),ctx.world());
        totem.setOwner(ctx.damageOwner());totem.setAnchorPos(place.blockPos());
        totem.setDamage(spell.ironsNouveau$damage(ctx.level(),ctx.caster()));totem.setSlownessAmplifier(spell.ironsNouveau$slow(ctx.level(),ctx.caster()));
        totem.setRadius(3+AugmentScaling.radius(ctx.stats().getAoeMultiplier()));
        float yaw=ctx.caster().getYHeadRot()+180;totem.moveTo(place.center().x,place.center().y,place.center().z,yaw,0);totem.setYHeadRot(yaw);totem.setYBodyRot(yaw);
        NativeSpellDamage.bind(totem,ctx.context());
        if(!EffectResources.spawnOnce(ctx,totem,EffectResources.ticks(120*ctx.duration())))return false;
        jp.aquafactory.apprenticecodex.utility.AudioTools.playSoundFromEntity(ctx.world(),totem,
            jp.aquafactory.apprenticecodex.registry.SoundRegistry.VANILLA_INSCRIBE_MANA.get(),net.minecraft.sounds.SoundSource.PLAYERS,.9f,1f,.04f);
        return true;
    }
}
