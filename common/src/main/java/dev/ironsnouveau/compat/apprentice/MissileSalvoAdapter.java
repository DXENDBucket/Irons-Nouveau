package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.*;
import dev.ironsnouveau.casting.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.flyswatter.FlySwatterLauncherEntity;
import jp.aquafactory.apprenticecodex.utility.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.*;
public final class MissileSalvoAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution ctx,HitResult hit){
        Entity selected=hit instanceof EntityHitResult e?e.getEntity():null;
        boolean enemy=selected!=null&&CombatTools.isValidCombatTarget(selected,ctx.damageOwner())&&!dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),selected);
        var anchor=enemy?ExecutionAnchor.entity(ctx.executor()==null?ctx.caster():ctx.executor(),ExecutionAnchor.Basis.EYES,Vec3.ZERO):ApprenticeAnchors.beneficial(ctx,hit);
        if(anchor==null||!anchor.valid(ctx.world(),ctx.context()))return false;
        var resolution=ctx.withTarget(hit).withExecutor(anchor.entity());
        var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),70);
        var frame=resolution.context();var target=enemy?selected:null;
        var driver=new CastExecution(){
            FlySwatterLauncherEntity launcher;GunBinding binding;
            public boolean start(CastSession session){
                launcher=new FlySwatterLauncherEntity(EntityRegistry.FLY_SWATTER_LAUNCHER.get(),ctx.world(),ctx.damageOwner());
                launcher.setDamage(GunKind.MISSILE.damage(ctx));launcher.setRadius((float)(3+AugmentScaling.radius(ctx.stats().getAoeMultiplier())));
                binding=new GunBinding(resolution,anchor,GunKind.MISSILE,session,launcher);((NativeGunState)launcher).ironsNouveau$gun(binding);
                launcher.setCombatOwnerUuid(ctx.damageOwner().getUUID());ApprenticeAnchors.place(launcher,binding.standby(),anchor.sample().direction());
                final Entity[] aim={target};
                if(aim[0]==null)binding.run(()->aim[0]=SummonedFirearmTools.resolveAssistedAim(ctx.damageOwner(),128,e->CombatTools.isValidCombatTarget(e,ctx.damageOwner())).hitEntity());
                if(aim[0]==null||!CombatTools.isValidCombatTarget(aim[0],ctx.damageOwner()))return false;
                var targets=ctx.world().getEntities(launcher,aim[0].getBoundingBox().inflate(AugmentScaling.radius(ctx.stats().getAoeMultiplier())),e->e.isAlive()&&CombatTools.isValidCombatTarget(e,ctx.damageOwner())&&!dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),e));
                if(targets.isEmpty())targets=java.util.List.of(aim[0]);
                int count=GunKind.MISSILE.shots(ctx.spell(),ctx.level(),ctx.caster());
                for(int i=0;i<count;i++)launcher.addLockOnTarget(targets.get(i%targets.size()));
                launcher.setOldPosAndRot();
                if(!EffectResources.spawnOnce(resolution,launcher,85))return false;
                binding.run(()->{launcher.startFiring(ctx.world(),ctx.damageOwner());launcher.releaseWeapon();});return true;
            }
            public boolean tick(CastSession session){return launcher.isRemoved()||!anchor.valid(ctx.world(),frame);}
            public void close(CastSession session,CastSession.EndReason reason){if(binding!=null)binding.ending=true;if(launcher!=null)launcher.discard();}
        };
        // BridgeGlyph reserves startup once; the session only charges explicit later activations.
        return CastSessions.start(new CastSession(ctx.world(),frame,plan,()->{var a=anchor.sample();return new CastAim(a.origin(),a.direction(),null);},driver,ignored->{}).billing(TriggerMana.of(frame),true));
    }
}
