package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.*;
import jp.aquafactory.apprenticecodex.entity.SummonWeaponEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import java.util.function.Supplier;

/** One spatial/payment scope for every native gun. No cast data is installed on the payer or ally. */
public final class GunBinding {
    private static final ThreadLocal<GunBinding> CURRENT=new ThreadLocal<>();
    public final Resolution ctx;public final ExecutionAnchor anchor;public final GunKind kind;public final CastSession session;
    public final SummonWeaponEntity weapon;private final SchoolWeights schools=SchoolDamage.current();
    private long nextPayment;public boolean ending;
    public GunBinding(Resolution ctx,ExecutionAnchor anchor,GunKind kind,CastSession session,SummonWeaponEntity weapon){
        this.ctx=ctx;this.anchor=anchor;this.kind=kind;this.session=session;this.weapon=weapon;nextPayment=ctx.world().getGameTime()+10;
    }
    public static GunBinding current(){return CURRENT.get();}
    public static boolean allowed(Entity target){
        var b=CURRENT.get();return b==null||target!=b.anchor.entity()&&!dev.arsconflux.api.targeting.Allies.areAllies(b.ctx.caster(),target);
    }
    public float yaw(){var d=anchor.sample().direction();return (float)Math.toDegrees(Math.atan2(-d.x,d.z));}
    public float pitch(){var d=anchor.sample().direction();return (float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance()));}
    public Vec3 standby(){
        var pose=anchor.sample();if(anchor.entity()==null)return pose.origin();
        var flat=Vec3.directionFromRotation(0,yaw());var back=flat.scale(-1);var right=new Vec3(back.z,0,-back.x);
        return pose.origin().add(back.scale(kind.back)).add(right.scale(kind.side)).add(0,kind.up,0);
    }
    public boolean scoped(java.util.function.BooleanSupplier action){
        var previous=CURRENT.get();CURRENT.set(this);
        try{return SpellPower.during(ctx.context(),schools,()->NativeSpellDamage.during(ctx.context(),schools,
            ()->EffectResources.paidChildren(ctx,240,action)));}
        finally{if(previous==null)CURRENT.remove();else CURRENT.set(previous);}
    }
    public void run(Runnable action){scoped(()->{action.run();return true;});}
    public boolean beforeTick(){
        if(ending)return true;
        if(!session.active()||!anchor.valid(ctx.world(),session.context())||!session.permitted()){
            session.finish(CastSession.EndReason.OWNER_GONE);return false;
        }
        if(kind.continuous()&&ctx.world().getGameTime()>=nextPayment){
            if(!session.activate(()->true)){session.finish(CastSession.EndReason.COMPLETED);return false;}
            nextPayment=ctx.world().getGameTime()+10;
        }
        return true;
    }
    /** Run a native raycast from the execution eyes, using the native weapon only as a temporary geometry reference. */
    public <T> T eyeRay(Entity source,Supplier<T> original,Supplier<T> redirected){
        if(source!=weapon.getOwner())return original.get();
        var old=weapon.position();float yaw=weapon.getYRot(),pitch=weapon.getXRot();var pose=anchor.sample();
        weapon.setPos(pose.origin().add(0,-weapon.getEyeHeight(),0));ApprenticeAnchors.place(weapon,weapon.position(),pose.direction());
        try{return redirected.get();}finally{weapon.setPos(old);weapon.setYRot(yaw);weapon.setXRot(pitch);}
    }
}
