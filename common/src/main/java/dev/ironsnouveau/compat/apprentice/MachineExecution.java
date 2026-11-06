package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.arsconflux.api.execution.*;
import dev.arsconflux.api.damage.NativeSpellDamage;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.entity.SummonWeaponEntity;
import jp.aquafactory.apprenticecodex.item.curios.craftsmansdelight.CraftsmansDelight;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;

/** Conflux owns the channel; native entities own their attacks and tool state machines. */
public final class MachineExecution implements CastExecution {
    private final Resolution ctx;
    private final ExecutionAnchor anchor;
    private final MachineKind kind;
    private final Entity target;
    private final BlockHitResult block;
    private final Vec3 ground;
    private final int duration;
    private final MagicData data = new MagicData();
    private SummonWeaponEntity weapon;
    private MachineBinding binding;
    private boolean movement;

    public MachineExecution(Resolution ctx,ExecutionAnchor anchor,MachineKind kind,Entity target,BlockHitResult block,Vec3 ground,int duration) {
        this.ctx=ctx;this.anchor=anchor;this.kind=kind;this.target=target;this.block=block;this.ground=ground;this.duration=duration;
    }
    public java.util.List<ExecutionClaim> claims(CastSession session) {
        return anchor.entity()==null?java.util.List.of():java.util.List.of(ExecutionClaim.channel(anchor.entity()));
    }
    public boolean start(CastSession session) {
        var actor=anchor.entity()==null?ctx.caster():anchor.entity();
        data.getSyncedData();data.initiateCast(ctx.spell(),ctx.level(),duration,CastSource.NONE,"");
        weapon=kind.create(ctx,actor,ground);
        binding=new MachineBinding(ctx,anchor,kind,session,weapon,target,block);
        ((NativeMachineState)weapon).ironsNouveau$machine(binding);
        weapon.setCombatOwnerUuid(ctx.damageOwner().getUUID());NativeSpellDamage.bind(weapon,ctx.context());
        if(kind!=MachineKind.WHEEL) ApprenticeAnchors.place(weapon,binding.standby(),anchor.sample().direction());
        else {
            var direction=anchor.sample().direction();var flat=new Vec3(direction.x,0,direction.z);
            ApprenticeAnchors.place(weapon,weapon.position(),flat.lengthSqr()>1e-8?flat:new Vec3(0,0,1));
        }
        weapon.setOldPosAndRot();
        if(!EffectResources.spawnOnce(ctx,weapon,duration+120))return false;
        ctx.spell().getCastStartSound().ifPresent(sound->ctx.world().playSound(null,weapon.blockPosition(),sound,net.minecraft.sounds.SoundSource.PLAYERS,.7f,1));
        if(kind!=MachineKind.WHEEL)ctx.world().playSound(null,weapon.blockPosition(),jp.aquafactory.apprenticecodex.registry.SoundRegistry.SAW_START.get(),net.minecraft.sounds.SoundSource.PLAYERS,1,1);
        updateMovement(session);return true;
    }
    public boolean tick(CastSession session) {
        if(weapon==null||weapon.isRemoved()||!anchor.valid(ctx.world(),session.context()))return true;
        data.handleCastDuration();updateMovement(session);
        var actor=anchor.entity()==null?ctx.caster():anchor.entity();
        CraftsmansDelight.applyCastingMobility(actor);
        return false;
    }
    private void updateMovement(CastSession session) {
        boolean slow=anchor.entity()!=null&&!CraftsmansDelight.isEquippedBy(anchor.entity());
        if(slow==movement)return;movement=slow;
        if(slow)MovementRestrictions.begin(anchor.entity(),session.id(),session.remainingTicks());
        else MovementRestrictions.end(anchor.entity(),session.id());
    }
    public void close(CastSession session,CastSession.EndReason reason) {
        MovementRestrictions.end(anchor.entity(),session.id());
        if(weapon==null)return;
        boolean normal=reason==CastSession.EndReason.COMPLETED||reason==CastSession.EndReason.EXPIRED;
        if(binding!=null)binding.ending=true;
        if(!weapon.isRemoved()) {
            if(normal)binding.run(()->kind.complete(ctx,anchor.entity()==null?ctx.caster():anchor.entity(),data,weapon));
            else weapon.discard();
        }
        data.resetAdditionalCastData();data.resetCastingState();
    }
}
