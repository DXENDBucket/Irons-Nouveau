package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.EffectResources;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.PlacementHelper;
import jp.aquafactory.apprenticecodex.spell.fieldoverseer.*;
import net.minecraft.world.phys.HitResult;
public final class FieldOverseerAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx,HitResult hit){
        var target=IcePlacement.target(ctx,hit);if(target==null)return false;
        var placement=PlacementHelper.resolve(ctx.world(),target,FieldOverseerStaffEntity::makePlacementAabb);if(placement.isEmpty())return false;var place=placement.get();
        if(!ctx.world().getEntitiesOfClass(FieldOverseerStaffEntity.class,place.placementBox().inflate(.1)).isEmpty())return false;
        var spell=(FieldOverseer)ctx.spell();var staff=new FieldOverseerStaffEntity(EntityRegistry.FIELD_OVERSEER_STAFF.get(),ctx.world());
        staff.setOwner(ctx.damageOwner());staff.configure(place.blockPos(),spell.getDamage(ctx.level(),ctx.caster()),spell.getRadius()+AugmentScaling.radius(ctx.stats().getAoeMultiplier()),spell.getConsumeManaPerAttack(ctx.level()),spell.getStaffMaxMana(ctx.level()),spell.getStaffHealth(ctx.level()));
        int duration=EffectResources.ticks(spell.getDuration()*ctx.duration());
        FieldOverseerManager.initialize(ctx.damageOwner(),staff,place.blockPos(),duration,new FieldOverseer.FieldOverseerCastData());
        staff.moveTo(place.center().x,place.center().y,place.center().z,ctx.caster().getYHeadRot(),0);
        return EffectResources.spawnOnce(ctx,staff,duration);
    }
}
