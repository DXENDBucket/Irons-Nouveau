package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import net.minecraft.world.phys.*;
import net.minecraft.core.*;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.spells.CastSource;
/** Only redirects native targeting; ignition policy, damage variants and presentation remain native. */
public final class CatchFlameAdapter implements LocationSpellAdapter {
 private static final ThreadLocal<HitResult> TARGET=new ThreadLocal<>();
 public static HitResult target(){return TARGET.get();}
 public boolean applyAt(Resolution ctx,HitResult hit){
  if(hit==null||!ctx.world().hasChunkAt(BlockPos.containing(hit.getLocation())))return false;
  if(hit instanceof EntityHitResult e&&dev.arsconflux.api.targeting.Allies.areAllies(ctx.caster(),e.getEntity()))return false;
  var previous=TARGET.get();TARGET.set(hit);
  try{return EffectResources.paidChildren(ctx,40,()->{ctx.spell().onCast(ctx.world(),ctx.level(),ctx.caster(),CastSource.NONE,new MagicData());return true;});}
  finally{if(previous==null)TARGET.remove();else TARGET.set(previous);}
 }
 /** Native private record cannot appear in our public adapter API. Constructor is resolved once, no registry lookup per tick. */
 public static Object nativeTarget(HitResult hit){
  try{return TargetConstructor.VALUE.newInstance(hit.getLocation(),hit instanceof BlockHitResult b?b.getBlockPos():null,hit instanceof BlockHitResult b?b.getDirection():null);}
  catch(ReflectiveOperationException e){throw new IllegalStateException("Apprentice CatchFlame target contract changed",e);}
 }
 private static final class TargetConstructor {
  static final java.lang.reflect.Constructor<?> VALUE=create();
  static java.lang.reflect.Constructor<?> create(){try{
   var c=Class.forName("jp.aquafactory.apprenticecodex.spell.catchflame.CatchFlame$CastTarget").getDeclaredConstructor(Vec3.class,BlockPos.class,Direction.class);c.setAccessible(true);return c;
  }catch(ReflectiveOperationException e){throw new ExceptionInInitializerError(e);}}
 }
}
