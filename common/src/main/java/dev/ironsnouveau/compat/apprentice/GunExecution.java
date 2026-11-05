package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.arsconflux.api.execution.*;
import jp.aquafactory.apprenticecodex.entity.SummonWeaponEntity;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.quickarms.QuickArmsHandgunEntity;
import jp.aquafactory.apprenticecodex.spell.commencefire.CommenceFireRifleEntity;
import jp.aquafactory.apprenticecodex.spell.breachingenemy.BreachingEnemyShotgunEntity;
import jp.aquafactory.apprenticecodex.spell.bulletstream.BulletStreamMinigunEntity;
import jp.aquafactory.apprenticecodex.spell.dualacrobat.DualAcrobatSmgEntity;
import jp.aquafactory.apprenticecodex.utility.*;
import jp.aquafactory.apprenticecodex.spell.silentassassin.*;
import jp.aquafactory.apprenticecodex.spell.lethalassault.LethalAssaultRifleEntity;
import jp.aquafactory.apprenticecodex.spell.fujin.FujinKatanaEntity;
public final class GunExecution implements CastExecution {
    private final Resolution ctx;private final ExecutionAnchor anchor;private final GunKind kind;private final boolean single;private final int shots;
    private SummonWeaponEntity weapon;private GunBinding binding;private int age,fired;
    public GunExecution(Resolution ctx,ExecutionAnchor anchor,GunKind kind,boolean single,int shots){this.ctx=ctx;this.anchor=anchor;this.kind=kind;this.single=single;this.shots=shots;}
    public java.util.List<ExecutionClaim> claims(CastSession s){return kind.continuous()&&anchor.entity()!=null?java.util.List.of(ExecutionClaim.channel(anchor.entity())):java.util.List.of();}
    public boolean start(CastSession s){
        float damage=kind.damage(ctx);var world=ctx.world();var owner=ctx.damageOwner();
        switch(kind){
            case QUICK->{var gun=new QuickArmsHandgunEntity(EntityRegistry.QUICK_ARMS_HANDGUN.get(),world,owner);gun.setRange(24);gun.setFireStandby(5,damage);weapon=gun;fired=1;}
            case RIFLE->{var gun=new CommenceFireRifleEntity(EntityRegistry.COMMENCE_FIRE_RIFLE.get(),world,owner);gun.setDamage(damage,200);weapon=gun;}
            case SHOTGUN->{var gun=new BreachingEnemyShotgunEntity(EntityRegistry.BREACHING_ENEMY_SHOTGUN.get(),world,owner);gun.setDamage(damage);gun.setRange(8);gun.setCount(12);weapon=gun;}
            case MINIGUN->{var gun=new BulletStreamMinigunEntity(EntityRegistry.BULLET_STREAM_MINIGUN.get(),world,owner);gun.setDamage(damage);gun.setSpellLevel(0);gun.setRange(32);gun.setSpinUpDelayTick(40);weapon=gun;}
            case DUAL->{var gun=new DualAcrobatSmgEntity(EntityRegistry.DUAL_ACROBAT_SMG.get(),world,owner);gun.setDamage(damage);gun.setRange(16);weapon=gun;}
            case SILENT->{weapon=new SilentAssassinRifleEntity(EntityRegistry.SILENT_ASSASSIN_RIFLE.get(),world,ctx.caster());}
            case LETHAL->{var gun=new LethalAssaultRifleEntity(EntityRegistry.LETHAL_ASSAULT_RIFLE.get(),world,owner);gun.startFiring(damage);weapon=gun;}
            case FUJIN->{var blade=new FujinKatanaEntity(EntityRegistry.FUJIN_KATANA.get(),world,owner);blade.setDamage(damage);blade.setProjectileRange(10);weapon=blade;}
            default->throw new IllegalArgumentException(kind.name());
        }
        binding=new GunBinding(ctx,anchor,kind,s,weapon);((NativeGunState)weapon).ironsNouveau$gun(binding);
        weapon.setCombatOwnerUuid(owner.getUUID());ApprenticeAnchors.place(weapon,binding.standby(),anchor.sample().direction());weapon.setOldPosAndRot();
        if(!EffectResources.spawnOnce(ctx,weapon,s.remainingTicks()+15))return false;
        if(kind==GunKind.SHOTGUN)binding.run(()->{var gun=(BreachingEnemyShotgunEntity)weapon;gun.prepareForFire();gun.fire(world);});
        if(kind==GunKind.RIFLE&&single)binding.run(()->fireRifle((CommenceFireRifleEntity)weapon));
        if(kind.continuous())MovementRestrictions.begin(anchor.entity(),s.id(),s.remainingTicks());return true;
    }
    public boolean tick(CastSession s){
        if(weapon==null||weapon.isRemoved()||!anchor.valid(ctx.world(),s.context()))return true;++age;
        if(kind==GunKind.SILENT&&fired==0){
            // Conflux already completed the native chant before this effect began. Fire once;
            // replaying onCastTick here would add a second, unscaled preparation delay.
            binding.run(()->((SilentAssassin)ctx.spell()).onCastCompleteWithWeapon(ctx.world(),ctx.level(),ctx.caster(),new io.redspace.ironsspellbooks.api.magic.MagicData(),false,(SilentAssassinRifleEntity)weapon));fired=1;
        }
        if(kind==GunKind.QUICK&&fired<shots&&age>=10&&(age-10)%5==0){binding.run(()->((QuickArmsHandgunEntity)weapon).fire(ctx.world(),kind.damage(ctx)));++fired;}
        if(kind==GunKind.RIFLE&&!single&&fired<shots)binding.run(()->{
            var gun=(CommenceFireRifleEntity)weapon;var result=SummonedFirearmTools.resolveAssistedAim(ctx.damageOwner(),64,e->CombatTools.isValidCombatTarget(e,ctx.damageOwner()));
            gun.setCastingReticleEffect((age-1)%10+1,10,result.hitPosition());
            if(age%10==0){fireRifle(gun);++fired;}
        });
        return false;
    }
    private void fireRifle(CommenceFireRifleEntity gun){
        var result=SummonedFirearmTools.resolveAssistedAim(ctx.damageOwner(),64,e->CombatTools.isValidCombatTarget(e,ctx.damageOwner()));
        boolean head=SummonedFirearmTools.isHeadShot(result);
        if(result.hitEntity()!=null)gun.damageTarget(result.hitEntity(),head,ctx.world());
        var type=switch(result.hitType()){case BLOCK->CommenceFireRifleEntity.HitTypes.BLOCK;case LIVING_ENTITY->CommenceFireRifleEntity.HitTypes.ENTITY;default->CommenceFireRifleEntity.HitTypes.MISS;};
        gun.fire(result.hitPosition(),ctx.world(),type,head);
    }
    public void close(CastSession s,CastSession.EndReason reason){
        MovementRestrictions.end(anchor.entity(),s.id());if(weapon==null)return;
        if(binding!=null)binding.ending=true;
        boolean normal=reason==CastSession.EndReason.COMPLETED||reason==CastSession.EndReason.EXPIRED;
        if(normal)weapon.releaseWeapon();else weapon.discard();
    }
}
