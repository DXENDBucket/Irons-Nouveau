package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import net.minecraft.world.phys.HitResult;
public final class ThermalWeaponAdapter implements LocationSpellAdapter {
 private final boolean process;
 public ThermalWeaponAdapter(boolean process){this.process=process;}
 public boolean applyAt(Resolution ctx,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(ctx,hit);if(anchor==null)return false;
  int duration=process?EffectResources.ticks(ctx.spell().getCastTime(ctx.level())*ctx.duration()):24;
  var plan=new CastPlan(ctx.definition().glyphId(),ctx.definition().spellId(),ctx.level(),(float)ctx.power(),new CastModifiers(0,1),duration);
  var frame=ctx.withTarget(hit).context().withExecutor(anchor.entity());
  // BridgeGlyph reserves startup once; the session only charges explicit later activations.
        return CastSessions.start(new CastSession(ctx.world(),frame,plan,()->{var p=anchor.sample();return new CastAim(p.origin(),p.direction(),anchor.entity()==null?null:anchor.entity().getUUID());},new ThermalWeaponExecution(ctx,anchor,process),ignored->{})
   .billing(TriggerMana.of(frame),true));
 }
}
