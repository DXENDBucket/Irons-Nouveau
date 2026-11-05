package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.config.SpellLevelConfig;
import dev.arsconflux.api.execution.ExecutionAnchor;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.*;
public final class GunAdapter implements LocationSpellAdapter {
    private final GunKind kind;private final boolean single;
    public GunAdapter(GunKind kind,boolean single){this.kind=kind;this.single=single;}
    private int divisor(int configured,AbstractSpell spell,int level,LivingEntity caster){return Math.max(1,configured>0?configured:kind.shots(spell,level,caster));}
    public int manaCost(AbstractSpell spell,int level,LivingEntity caster){return single?RecastCooldowns.perShot(spell.getManaCost(level),divisor(SpellLevelConfig.GUN_SHOT_MANA_DIVISOR.get(),spell,level,caster)):Math.max(0,spell.getManaCost(level));}
    public int chantTicks(AbstractSpell spell,int level,LivingEntity caster,int ticks){return single?RecastCooldowns.perShot(ticks,divisor(SpellLevelConfig.GUN_SHOT_CHANT_DIVISOR.get(),spell,level,caster)):ticks;}
    public int cooldownShots(AbstractSpell spell,int level,LivingEntity caster){return single?divisor(SpellLevelConfig.GUN_SHOT_COOLDOWN_DIVISOR.get(),spell,level,caster):1;}
    public boolean applyAt(Resolution ctx,HitResult hit){
        var anchor=ApprenticeAnchors.beneficial(ctx,hit);
        if(anchor==null)return false;
        int shots=single?1:kind.shots(ctx.spell(),ctx.level(),ctx.caster());
        int duration=kind.continuous()?EffectResources.ticks(ctx.spell().getCastTime(ctx.level())*ctx.duration()):switch(kind){
            case QUICK->shots*5+8;case RIFLE->(single?0:shots*10)+10;case SHOTGUN->16;case SILENT->14;case LETHAL->22;default->240;};
        var frame=ctx.withTarget(hit).context().withExecutor(anchor.entity());
        var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),duration);
        // BridgeGlyph reserves startup once; the session only charges explicit later activations.
        return CastSessions.start(new CastSession(ctx.world(),frame,plan,()->{var a=anchor.sample();return new CastAim(a.origin(),a.direction(),anchor.entity()==null?null:anchor.entity().getUUID());},new GunExecution(ctx.withTarget(hit).withExecutor(anchor.entity()),anchor,kind,single,shots),ignored->{})
                .billing(TriggerMana.of(frame),true));
    }
}
