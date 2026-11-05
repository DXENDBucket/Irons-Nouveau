package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.SchoolDamage;
import jp.aquafactory.apprenticecodex.utility.CombatTools;
import net.minecraft.world.phys.*;
/** Native cast retains charge-on-success, sound and impact particles; only selection changes. */
public final class ArcaneBlastAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  if(!(hit instanceof EntityHitResult e)||!CombatTools.isValidCombatTarget(e.getEntity(),ctx.damageOwner())||dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),e.getEntity()))return false;
  return SpellPower.during(ctx.context(),SchoolDamage.current(),()->NativeSpellDamage.during(ctx.context(),()->ArcaneBlastScope.call(e,ctx.damageOwner(),()->ctx.spell().onCast(ctx.world(),ctx.level(),ctx.caster(),io.redspace.ironsspellbooks.api.spells.CastSource.NONE,new io.redspace.ironsspellbooks.api.magic.MagicData()))));
 }
}
