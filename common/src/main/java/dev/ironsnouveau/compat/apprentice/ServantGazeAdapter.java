package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeServantAccess;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.servantgaze.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;

public final class ServantGazeAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx, HitResult hit) {
        var anchor=ApprenticeAnchors.beneficial(ctx,hit);
        if(anchor==null || !(anchor.entity() instanceof ServerPlayer actor))return false;
        // Native support staff follows its recipient. Do not stack autonomous copies or disturb a native cast.
        for(var entity:ctx.world().getAllEntities())
            if(entity instanceof ServantGazeStaffEntity staff && !staff.isRemoved() && staff.getOwner()==actor)return false;
        var spell=(ServantGaze)ctx.spell();
        var access=(ApprenticeServantAccess)spell;
        int duration=EffectResources.ticks(spell.getDuration()*ctx.duration());
        var staff=new ServantGazeStaffEntity(EntityRegistry.SERVANT_GAZE_STAFF.get(),ctx.world(),actor);
        ServantGazeManager.initialize(actor,staff,duration,new ServantGaze.ServantGazeCastData(ctx.level(),
                access.ironsNouveau$damage(ctx.level(),ctx.caster()),access.ironsNouveau$radius(),spell.getConsumeManaPerAttack(ctx.level())));
        staff.setPos(staff.getStandbyPosition());
        return EffectResources.spawnOnce(ctx.withExecutor(actor),staff,duration);
    }
}
