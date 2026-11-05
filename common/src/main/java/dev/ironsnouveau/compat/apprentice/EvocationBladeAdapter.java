package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.mixin.*;
import dev.arsconflux.api.execution.*;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.*;
import jp.aquafactory.apprenticecodex.entity.SummonWeaponEntity;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.slashblade.SlashBladeKatanaEntity;
import jp.aquafactory.apprenticecodex.spell.precisionjack.PrecisionJackKnifeEntity;
import net.minecraft.world.phys.HitResult;
public final class EvocationBladeAdapter implements LocationSpellAdapter {
    private final boolean precision;
    public EvocationBladeAdapter(boolean precision){this.precision=precision;}
    public boolean applyAt(Resolution raw,HitResult hit){
        var anchor=ApprenticeAnchors.beneficial(raw,hit);if(anchor==null)return false;
        var ctx=raw.withTarget(hit).withExecutor(anchor.entity());var frame=ctx.context();var schools=SchoolDamage.current();
        var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),16);
        var execution=new CastExecution(){
            SummonWeaponEntity weapon;boolean hitDone;
            public java.util.List<ExecutionClaim> claims(CastSession s){return anchor.entity()==null?java.util.List.of():java.util.List.of(ExecutionClaim.action(anchor.entity()));}
            public boolean start(CastSession s){
                if(precision){
                    var blade=new PrecisionJackKnifeEntity(EntityRegistry.PRECISION_JACK_KNIFE.get(),ctx.world(),ctx.damageOwner());
                    var a=(ApprenticePrecisionAccess)ctx.spell();blade.setDamage(a.ironsNouveau$damage());blade.setLootingBonus(a.ironsNouveau$looting(ctx.level(),ctx.caster()));
                    blade.setDuplicateDropChancePercent(a.ironsNouveau$duplicate(ctx.level(),ctx.caster()));weapon=blade;
                }else{
                    var blade=new SlashBladeKatanaEntity(EntityRegistry.SLASH_BLADE_KATANA.get(),ctx.world(),ctx.damageOwner());
                    var a=(ApprenticeSlashAccess)ctx.spell();blade.setDamage(a.ironsNouveau$damage(ctx.level(),ctx.caster()));blade.setBlockPenetrationDamageMultiplier(a.ironsNouveau$penetration(ctx.level()));weapon=blade;
                }
                CelestialOrigin.bind(weapon,ctx,anchor);weapon.setCombatOwnerUuid(ctx.damageOwner().getUUID());((AnchoredWeaponState)weapon).ironsNouveau$anchor(anchor);
                EvocationBladePose.place(weapon,anchor,precision);weapon.setOldPosAndRot();
                if(!EffectResources.spawnOnce(ctx,weapon,17))return false;
                if(precision)((PrecisionJackKnifeEntity)weapon).prepare();else ((SlashBladeKatanaEntity)weapon).setStandby();return true;
            }
            public boolean tick(CastSession s){
                if(weapon.isRemoved()||!anchor.valid(ctx.world(),frame))return true;
                if(!hitDone){hitDone=true;EvocationBladePose.place(weapon,anchor,precision);
                    SpellPower.during(frame,schools,()->NativeSpellDamage.during(frame,schools,()->{CelestialOrigin.run(weapon,()->{if(precision)((PrecisionJackKnifeEntity)weapon).slice(ctx.world());else ((SlashBladeKatanaEntity)weapon).slash(ctx.world());});return true;}));}
                return false;
            }
            public void close(CastSession s,CastSession.EndReason reason){if(weapon!=null)weapon.releaseWeapon();}
        };
        return CastSessions.start(new CastSession(ctx.world(),frame,plan,()->{var pose=anchor.sample();return new CastAim(pose.origin(),pose.direction(),anchor.entity()==null?null:anchor.entity().getUUID());},execution,ignored->{}).billing(TriggerMana.of(frame),true));
    }
}
