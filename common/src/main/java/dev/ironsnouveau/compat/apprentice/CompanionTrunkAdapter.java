package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.ApprenticeTrunkAccess;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.companiontrunk.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;
/** Storage remains native player capability data, never a temporary EffectResources lease. */
public final class CompanionTrunkAdapter implements LocationSpellAdapter {
 public boolean applyAt(Resolution ctx,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(ctx,hit);if(anchor==null||!(anchor.entity() instanceof ServerPlayer actor))return false;
  var data=Capabilities.getSpellDataOrNull(actor);if(data==null||Capabilities.getCompanionTrunkInventoryOrNull(actor)==null)return false;
  var state=data.get(CodexSpellStateTypeRegister.COMPANION_TRUNK_STATE);
  if(state.active){
   var old=state.getTrunkUuid()==null?null:ctx.world().getEntity(state.getTrunkUuid());var oldPos=old==null?null:old.position();
   if(CompanionTrunkManager.tryDeactivate(actor))return true;
   // Native tryDeactivate returns false even for a successful recall of a loaded trunk.
   return old!=null&&!old.isRemoved()&&oldPos.distanceToSqr(old.position())>1e-8;
  }
  CompanionTrunkManager.activate(actor,((ApprenticeTrunkAccess)ctx.spell()).ironsNouveau$health(ctx.level(),ctx.caster()));
  var result=data.get(CodexSpellStateTypeRegister.COMPANION_TRUNK_STATE);
  var entity=result.getTrunkUuid()==null?null:ctx.world().getEntity(result.getTrunkUuid());
  if(entity instanceof CompanionTrunkEntity&&!entity.isRemoved())return true;
  CompanionTrunkManager.tryDeactivate(actor);return false;
 }
}
