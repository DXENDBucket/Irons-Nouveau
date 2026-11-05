package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.execution.*;
import dev.arsconflux.api.school.*;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.HolyDefenseAdapter.Kind;
import dev.ironsnouveau.mixin.ApprenticePhalanxGuardAccess;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.mixin.LivingEntityAccessor;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import jp.aquafactory.apprenticecodex.spell.AbstractSummonWeaponSpell.SummonWeaponSpellCastData;
import jp.aquafactory.apprenticecodex.spell.forcefield.ForceField;
import jp.aquafactory.apprenticecodex.spell.mysticshield.MysticShieldDefenseEvent;
import jp.aquafactory.apprenticecodex.spell.phalanxcharge.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** One native defense on a real actor. Local cast data and the original payment account stay separate. */
public final class HolyDefenseExecution implements CastExecution, ApprenticeChannelScope.Frame {
    private final Resolution ctx;
    private final ExecutionAnchor anchor;
    private final Kind kind;
    private final int duration;
    private final MagicData data = new MagicData();
    private final SchoolWeights schools = SchoolDamage.current();
    private CastSession session;
    private PhalanxWeaponryEntity weapon;
    private int age;
    private long lastFlash=Long.MIN_VALUE;
    private boolean started, closing, pendingThrust;
    public HolyDefenseExecution(Resolution ctx, ExecutionAnchor anchor, Kind kind, int duration) {
        this.ctx=ctx; this.anchor=anchor; this.kind=kind; this.duration=duration;
    }
    public Kind kind() { return kind; }
    public Resolution resolution() { return ctx; }
    public MagicData data() { return data; }
    public LivingEntity actor() { return anchor.entity(); }
    public Vec3 eyes() { return actor().getEyePosition(); }
    public Vec3 direction() { return anchor.sample().direction(); }
    public int elapsed() { return age; }
    public boolean repair() { return false; }
    public boolean charge() { return false; }
    public boolean ray() { return false; }
    public boolean atPosition() { return false; }
    public ManaChargePools.Kind restorePool() { return ManaChargePools.Kind.UNSUPPORTED; }
    public void cancel() { if (session != null) session.finish(CastSession.EndReason.COMPLETED); }
    public boolean active() { return session != null && session.active() && !closing; }
    public boolean present() { return active() || pendingThrust; }
    public boolean prepare() {
        if (HolyDefenses.occupied(actor(), kind)) return false;
        var nativeData=MagicData.getPlayerMagicData(actor());
        if (nativeData != null && nativeData.isCasting() && nativeData.getCastingSpellId().equals(ctx.spell().getSpellId())) return false;
        data.getSyncedData(); data.initiateCast(ctx.spell(),ctx.level(),duration,CastSource.NONE,"");
        return true;
    }
    public boolean scoped(java.util.function.BooleanSupplier action) {
        return ApprenticeChannelScope.call(this, () -> SpellPower.during(ctx.context(),schools,
                () -> NativeSpellDamage.during(ctx.context(),schools, () -> EffectResources.paidChildren(ctx,duration+100,action))));
    }
    public java.util.List<ExecutionClaim> claims(CastSession s) { return java.util.List.of(ExecutionClaim.channel(actor())); }
    public boolean start(CastSession s) {
        session=s; if (!anchor.valid(ctx.world(),s.context())) return false;
        HolyDefenses.put(this); started=true;
        boolean ok=scoped(() -> {
            ctx.spell().onServerPreCast(ctx.world(),ctx.level(),actor(),data);
            if (kind == Kind.PHALANX) {
                weapon=((PhalanxCharge)ctx.spell()).onCastNoWeapon(ctx.world(),ctx.level(),actor(),data);
                if (weapon.isRemoved() || ctx.world().getEntity(weapon.getId()) != weapon) return false;
                ((NativePhalanxState)weapon).ironsNouveau$defense(this);
                weapon.setCombatOwnerUuid(ctx.damageOwner().getUUID());
                var cast=new SummonWeaponSpellCastData(); cast.setEntity(weapon); data.setAdditionalCastData(cast);
            } else if (kind == Kind.MYSTIC) {
                if (!MysticShieldDefenseEvent.spawnShieldEntity(ctx.world(),actor())) return false;
                MysticShieldDefenseEvent.resetStoredDamage(actor());
            }
            ctx.spell().onServerCastTick(ctx.world(),ctx.level(),actor(),data); return true;
        });
        if (ok) { MovementRestrictions.begin(actor(),s.id(),duration); updateNpcGuard(); }
        return ok;
    }
    public boolean tick(CastSession s) {
        if (!anchor.valid(ctx.world(),s.context()) || !s.permitted() || kind==Kind.PHALANX && (weapon==null || weapon.isRemoved())) return true;
        ++age; data.handleCastDuration();
        if (age%10==0 && !s.activate(() -> true)) return true;
        scoped(() -> { ctx.spell().onServerCastTick(ctx.world(),ctx.level(),actor(),data); return true; });
        updateNpcGuard(); return false;
    }
    /** Native interception is charged in addition to channel upkeep, to the original account. */
    public void interceptPayment() {
        boolean paid=scoped(() -> {
            int amount=(int)Math.ceil(ForceField.getDrainManaPerHit(ctx.level(),ctx.caster()));
            return TriggerMana.of(ctx.context()).triggerAmount(Math.max(0,amount), () -> true);
        });
        if (!paid) cancel();
    }
    public void flash() {
        long now=ctx.world().getGameTime();
        if (weapon==null || weapon.isRemoved() || lastFlash!=Long.MIN_VALUE && now-lastFlash<10) return;
        lastFlash=now; weapon.triggerGuardFlash(ctx.world());
        ctx.world().playSound(null,actor().getX(),actor().getY(),actor().getZ(),jp.aquafactory.apprenticecodex.registry.SoundRegistry.FORCE_FIELD.get(),net.minecraft.sounds.SoundSource.PLAYERS,.9f,1);
    }
    public void counterspell() {
        if (kind==Kind.MYSTIC) actor().getPersistentData().putBoolean("ApprenticeCodexMysticShieldCounterspellInterrupted",true);
        cancel();
    }
    public void close(CastSession s, CastSession.EndReason reason) {
        closing=true; MovementRestrictions.end(actor(),s.id());
        boolean finish=reason==CastSession.EndReason.COMPLETED || reason==CastSession.EndReason.EXPIRED;
        if (started) scoped(() -> {
            if (!finish) {
                if (kind==Kind.MYSTIC) actor().getPersistentData().putBoolean("ApprenticeCodexMysticShieldCounterspellInterrupted",true);
                if (weapon!=null) { weapon.releaseWeapon(); data.resetAdditionalCastData(); }
            }
            ctx.spell().onServerCastComplete(ctx.world(),ctx.level(),actor(),data,!finish); return true;
        });
        pendingThrust=finish && weapon!=null && !weapon.isRemoved();
        if (!pendingThrust) HolyDefenses.remove(this);
        if (!pendingThrust) { clearNpcGuard(); if (kind==Kind.PHALANX) dev.ironsnouveau.platform.Effects.remove(actor(),EffectRegistry.PHALANX_STANCE); }
        data.resetAdditionalCastData(); data.resetCastingState();
    }
    /** Native weapon continues its brief standby/thrust after the channel, with the same context. */
    public boolean weaponTick(java.util.function.BooleanSupplier action) {
        if (!actor().isAlive() || actor().isRemoved() || !ctx.caster().isAlive() || ctx.caster().isRemoved()
                || actor().level()!=ctx.world() || ctx.caster().level()!=ctx.world() || !anchor.valid(ctx.world(),ctx.context())
                || !dev.ironsnouveau.api.GlyphAccessEvent.allowed(ctx.caster(),ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),dev.ironsnouveau.api.GlyphAccessEvent.Action.RESOLVE)) {
            weapon.releaseWeapon(); clearNpcGuard(); return false;
        }
        boolean result=scoped(action); updateNpcGuard();
        if (weapon.isRemoved()) clearNpcGuard();
        return result;
    }
    public void weaponRemoved() {
        pendingThrust=false; clearNpcGuard();
        dev.ironsnouveau.platform.Effects.remove(actor(),EffectRegistry.PHALANX_STANCE);
        HolyDefenses.remove(this);
        if (active()) session.finish(CastSession.EndReason.OWNER_GONE);
    }
    private void updateNpcGuard() {
        if (kind!=Kind.PHALANX || actor() instanceof Player) return;
        if (!dev.ironsnouveau.platform.Effects.has(actor(),EffectRegistry.PHALANX_STANCE) || actor().isPassenger()) { clearNpcGuard(); return; }
        if (actor().isUsingItem() && !ApprenticePhalanxGuardAccess.ironsNouveau$isVirtual(actor().getUseItem())) return;
        var access=(LivingEntityAccessor)actor();
        if (!ApprenticePhalanxGuardAccess.ironsNouveau$isVirtual(actor().getUseItem())) access.apprenticecodex$setUseItem(ApprenticePhalanxGuardAccess.ironsNouveau$shield());
        access.apprenticecodex$setUseItemRemaining(71995);
        access.apprenticecodex$setLivingEntityFlag(2,true); access.apprenticecodex$setLivingEntityFlag(1,true);
    }
    private void clearNpcGuard() {
        if (kind!=Kind.PHALANX) return;
        if (!(actor() instanceof Player) && ApprenticePhalanxGuardAccess.ironsNouveau$isVirtual(actor().getUseItem())) actor().stopUsingItem();
    }
}
