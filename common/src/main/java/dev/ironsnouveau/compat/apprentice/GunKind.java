package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.*;
import io.redspace.ironsspellbooks.api.spells.AbstractSpell;
import net.minecraft.world.entity.LivingEntity;
public enum GunKind {
    QUICK("quick_arms",-.6,.9,-.1), RIFLE("commence_fire",-.3,-.9,.2),
    SHOTGUN("breaching_enemy",-.8,1.1,.1), MINIGUN("bullet_stream",-.3,1,-.7),
    DUAL("dual_acrobat",-.5,0,-.25), MISSILE("fly_swatter",-.3,-.9,.2),
    SILENT("silent_assassin",-.8,1.1,.1), LETHAL("lethal_assault",-.8,1.1,.1), FUJIN("fujin",0,0,-.75);
    public final String id;public final double back,side,up;
    GunKind(String id,double back,double side,double up){this.id=id;this.back=back;this.side=side;this.up=up;}
    public boolean continuous(){return this==MINIGUN||this==DUAL||this==FUJIN;}
    public int shots(AbstractSpell spell,int level,LivingEntity caster){return switch(this){
        case QUICK->((jp.aquafactory.apprenticecodex.spell.quickarms.QuickArms)spell).getActivateCount(level,caster)+1;
        case RIFLE->((jp.aquafactory.apprenticecodex.spell.commencefire.CommenceFire)spell).getActivateCount(level,caster);
        case MISSILE->((jp.aquafactory.apprenticecodex.spell.flyswatter.FlySwatter)spell).getActivateCount(level,caster);
        default->1;};}
    public float damage(Resolution ctx){return switch(this){
        case QUICK->((ApprenticeQuickArmsAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());
        case RIFLE->((ApprenticeCommenceFireAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());
        case SHOTGUN->((ApprenticeBreachingEnemyAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());
        case MINIGUN->((ApprenticeBulletStreamAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());
        case DUAL->((ApprenticeDualAcrobatAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());
        case SILENT->((ApprenticeSilentAccess)ctx.spell()).ironsNouveau$damage();
        case LETHAL->((ApprenticeLethalAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());
        case FUJIN->((ApprenticeFujinAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());
        case MISSILE->((ApprenticeFlySwatterAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster());};}
}
