package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.mixin.ApprenticeBoundSwordAccess;
import dev.ironsnouveau.platform.ApprenticeBoundItems;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.capability.Capabilities;
import jp.aquafactory.apprenticecodex.capability.codexspelldata.CodexSpellStateTypeRegister;
import jp.aquafactory.apprenticecodex.spell.boundbow.*;
import jp.aquafactory.apprenticecodex.spell.boundsword.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.HitResult;
public final class BoundWeaponAdapter implements LocationSpellAdapter {
 private final boolean bow;
 public BoundWeaponAdapter(boolean bow){this.bow=bow;}
 public boolean applyAt(Resolution ctx,HitResult hit){
  var anchor=ApprenticeAnchors.beneficial(ctx,hit);if(anchor==null||!(anchor.entity() instanceof ServerPlayer actor))return false;
  var data=Capabilities.getSpellDataOrNull(actor);if(data==null)return false;
  if(bow?data.get(CodexSpellStateTypeRegister.BOUND_BOW_STATE).active:data.get(CodexSpellStateTypeRegister.BOUND_SWORD_STATE).active)return false;
  BoundWeaponScope.run(ctx.duration(),()->{
   if(bow){var spell=(BoundBow)ctx.spell();BoundBowManager.activate(actor,ctx.level(),CastSource.NONE,MagicData.getPlayerMagicData(actor),spell,spell.getPowerLevel(ctx.level(),ctx.caster()),ApprenticeBoundItems.summonDamage(ctx.caster()));}
   else BoundSwordManager.activate(actor,ctx.level(),CastSource.NONE,MagicData.getPlayerMagicData(actor),(BoundSword)ctx.spell(),((ApprenticeBoundSwordAccess)ctx.spell()).ironsNouveau$damage(ctx.level(),ctx.caster()),actor.isShiftKeyDown());
  });
  boolean active=bow?data.get(CodexSpellStateTypeRegister.BOUND_BOW_STATE).active:data.get(CodexSpellStateTypeRegister.BOUND_SWORD_STATE).active;
  if(active&&bow){ApprenticeBoundItems.mark(actor.getMainHandItem());actor.containerMenu.broadcastFullState();}
  return active;
 }
}
