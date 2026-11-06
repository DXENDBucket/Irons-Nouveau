package dev.ironsnouveau.compat.apprentice;

import dev.arsconflux.api.context.CastContext;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.projectile.ImpactTriggers;
import dev.arsconflux.api.school.*;
import dev.ironsnouveau.casting.CastSession;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;

/** One native potion impact, with success receipts for damage, status changes and lingering clouds. */
public final class AlchemyBinding {
    private static final ThreadLocal<AlchemyBinding> CURRENT=new ThreadLocal<>();
    public final CastContext context;
    public final boolean extracted;
    private final SchoolWeights schools=SchoolDamage.current();
    public CastSession session;
    private boolean cloudCreated;

    public AlchemyBinding(CastContext context,boolean extracted,CastSession session) {
        this.context=context;this.extracted=extracted;this.session=session;
    }
    public void run(Runnable action) {
        var old=CURRENT.get();CURRENT.set(this);
        try { SpellPower.during(context,schools,()->NativeSpellDamage.during(context,schools,()->{action.run();return true;})); }
        finally { if(old==null)CURRENT.remove();else CURRENT.set(old); }
    }
    public void hit(Entity projectile,HitResult hit,Runnable original) {
        if(projectile.isRemoved())return;
        if(session!=null&&!session.permitted()){projectile.discard();return;}
        projectile.setPos(hit.getLocation());
        var living=hit instanceof EntityHitResult selected&&selected.getEntity() instanceof LivingEntity target?target:null;
        float health=living==null?0:living.getHealth(),absorption=living==null?0:living.getAbsorptionAmount();
        var effects=extracted&&living!=null?snapshot(living):java.util.List.<String>of();
        cloudCreated=false;
        boolean accepted=ImpactTriggers.resolve(hit,ImpactTriggers.Policy.ENTITY_DAMAGE,()->run(original));
        if(extracted&&living!=null)accepted|=health!=living.getHealth()||absorption!=living.getAbsorptionAmount()||!effects.equals(snapshot(living));
        if(extracted&&projectile instanceof net.minecraft.world.entity.projectile.ThrownPotion potion
                &&potion.getItem().is(net.minecraft.world.item.Items.LINGERING_POTION))accepted=cloudCreated;
        if(session!=null&&(accepted||cloudCreated))session.impact(hit);
    }
    private static java.util.List<String> snapshot(LivingEntity target) {
        return target.getActiveEffects().stream().map(e->e.getDescriptionId()+":"+e.getAmplifier()+":"+e.getDuration()).sorted().toList();
    }
    public static void cloud(Entity cloud) {
        var binding=CURRENT.get();
        if(binding!=null&&cloud instanceof AreaEffectCloud){
            binding.cloudCreated=true;
            NativeSpellDamage.bind(cloud,binding.context,binding.schools);
        }
    }
    public static boolean protects(Entity target) {
        var binding=CURRENT.get();
        // Native phials protect allies and allow self splash; extracted potions keep vanilla potion targeting.
        return binding!=null&&!binding.extracted&&target!=binding.context.caster()
                &&dev.arsconflux.api.targeting.Allies.areAllies(binding.context.caster(),target);
    }
}
