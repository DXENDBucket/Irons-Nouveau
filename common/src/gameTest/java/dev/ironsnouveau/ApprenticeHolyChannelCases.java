package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.LivingCaster;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.arsconflux.api.context.*;
import dev.arsconflux.api.resource.*;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.glyph.BridgeGlyph;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.spell.lockonray.LockOnRayLaserEntity;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class ApprenticeHolyChannelCases {
 static void face(LivingEntity e){e.setYRot(-90);e.setYHeadRot(-90);e.setXRot(0);}
 static ItemStack damaged(Item item,int damage){var stack=new ItemStack(item);stack.setDamageValue(damage);return stack;}
 static void apply(GameTestHelper h,LivingEntity caster,String id,HitResult hit,AtomicInteger balance){ApprenticeFireCases.apply(h,caster,id,hit,balance);}
 static void applyAccount(GameTestHelper h,LivingEntity caster,String id,HitResult hit,ResourceAccount account){
  var glyph=(BridgeGlyph)part(id);var context=new SpellContext(h.getLevel(),new Spell(MethodTouch.INSTANCE,glyph),caster,LivingCaster.from(caster),ItemStack.EMPTY);
  CastContexts.bind(context,CastContext.of(context,hit,account));glyph.onResolve(hit,h.getLevel(),caster,new SpellStats.Builder().build(),context,new SpellResolver(context));
 }
 static List<LockOnRayLaserEntity> rays(GameTestHelper h,LivingEntity owner){return h.getLevel().getEntitiesOfClass(LockOnRayLaserEntity.class,owner.getBoundingBox().inflate(40)).stream().filter(e->e.getOwner()==owner).toList();}
 public static void registration(GameTestHelper h){
  for(var name:List.of("mana_mending","mana_charge","lock_on_ray")){
   var glyph=part(name);h.assertTrue(glyph instanceof BridgeGlyph&&!((BridgeGlyph)glyph).nativeSelf(),"Manual channel "+name);
   h.assertTrue(glyph.getLocalizationKey().equals("spell.apprenticecodex."+name),"Official native name "+name);
   h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Real scroll recipe "+name);
   h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI ability hints "+name);
  }h.succeed();
 }
 public static void mendingAllySwap(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,4,4);ApprenticeFireCases.ally(h,caster,actor);
  var off=damaged(Items.IRON_SWORD,100);var main=damaged(Items.IRON_PICKAXE,100);var payer=damaged(Items.IRON_SHOVEL,100);
  actor.setItemSlot(EquipmentSlot.OFFHAND,off);actor.setItemSlot(EquipmentSlot.MAINHAND,main);caster.setItemSlot(EquipmentSlot.MAINHAND,payer);
  var mana=new AtomicInteger(10000);apply(h,caster,"mana_mending",new EntityHitResult(actor),mana);
  h.runAfterDelay(11,()->{h.assertTrue(off.getDamageValue()<100&&main.getDamageValue()==100&&payer.getDamageValue()==100,"Native offhand priority applies only to recipient equipment");actor.setItemSlot(EquipmentSlot.OFFHAND,damaged(Items.IRON_SWORD,off.getDamageValue()));});
  var stopped=new AtomicInteger();h.runAfterDelay(15,()->stopped.set(mana.get()));
  h.runAfterDelay(25,()->{h.assertTrue(mana.get()==stopped.get()&&actor.getOffhandItem().getDamageValue()==off.getDamageValue(),"New item identity cancels before further repairs or fees");h.succeed();});
 }
 public static void mendingCompletionAndIsolation(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());var item=damaged(Items.IRON_PICKAXE,1);player.setItemSlot(EquipmentSlot.MAINHAND,item);
  var global=MagicData.getPlayerMagicData(player);global.getSyncedData();var unrelated=SpellRegistry.getSpell(Locations.id("irons_spellbooks:heal"));global.initiateCast(unrelated,1,1000,CastSource.NONE,"");
  var mana=new AtomicInteger(10000);apply(h,player,"mana_mending",new EntityHitResult(player),mana);var paid=new AtomicInteger();
  h.runAfterDelay(13,()->{h.assertTrue(item.getDamageValue()==0,"Native repair reaches full durability");h.assertTrue(global.isCasting()&&global.getCastingSpellId().equals(unrelated.getSpellId()),"Completion does not reset another real Iron cast");paid.set(mana.get());});
  h.runAfterDelay(25,()->{h.assertTrue(mana.get()==paid.get(),"Finished repair has no later upkeep");global.resetCastingState();h.succeed();});
 }
 public static void rejection(GameTestHelper h){
  var caster=cow(h,1,1);var enemy=cow(h,4,4);var mana=new AtomicInteger(10000);
  apply(h,caster,"mana_mending",new EntityHitResult(caster),mana);h.assertTrue(mana.get()==10000,"No damaged held item is rejected unpaid");
  enemy.setItemSlot(EquipmentSlot.MAINHAND,damaged(Items.IRON_PICKAXE,100));apply(h,caster,"mana_mending",new EntityHitResult(enemy),mana);h.assertTrue(mana.get()==10000,"Enemy cannot execute repair");
  apply(h,caster,"mana_charge",new EntityHitResult(caster),mana);h.assertTrue(!CastSessions.isCasting(caster),"Unknown custom recovery account has no phantom session");
  h.succeed();
 }
 public static void arsCharge(GameTestHelper h){
  var caster=cow(h,2,2);MobMana.configure(caster,new MobMana.Profile(1000,0));var pool=ArsManaPools.of(caster);pool.set(0);
  var account=new ArsManaAccount(LivingCaster.from(caster));applyAccount(h,caster,"mana_charge",new EntityHitResult(caster),account);
  h.assertTrue(pool.current()>0&&pool.current()<1000,"First native recharge pulse enters actual Ars storage");pool.set(999);
  h.runAfterDelay(12,()->{h.assertTrue(pool.current()==1000,"Ars restoration caps at real capacity");caster.discard();h.succeed();});
 }
 public static void ironCharge(GameTestHelper h){
  var player=HolyTestPlatform.player(h,new AtomicInteger());var data=MagicData.getPlayerMagicData(player);data.getSyncedData();data.setMana(0);
  var account=new ResourceAccount(){public Object reservationKey(){return ResourcePoolKey.of("irons_spellbooks:mana",player);}public boolean canSpend(int amount){return true;}public void spend(int amount){}};
  applyAccount(h,player,"mana_charge",new EntityHitResult(player),account);
  h.assertTrue(data.getMana()>0,"Recovery reaches the real Iron MagicData, not detached channel data");
  var unrelated=SpellRegistry.getSpell(Locations.id("irons_spellbooks:heal"));data.initiateCast(unrelated,1,1000,CastSource.NONE,"");
  h.runAfterDelay(12,()->{h.assertTrue(data.getMana()>0&&data.isCasting()&&data.getCastingSpellId().equals(unrelated.getSpellId()),"Subsequent recharge leaves native cast identity intact");player.discard();h.succeed();});
 }
 public static void rayFullAndMana(GameTestHelper h){
  var caster=cow(h,2,4);face(caster);var target=cow(h,12,4);caster.setPos(caster.position().add(0,80,0));target.setPos(target.position().add(0,80,0));ApprenticeFireCases.tough(target);var mana=new AtomicInteger(10000);
  apply(h,caster,"lock_on_ray",new EntityHitResult(target),mana);int initial=mana.get();
  h.runAfterDelay(16,()->h.assertTrue(rays(h,caster).isEmpty(),"Native warm-up retained"));
  h.runAfterDelay(23,()->{h.assertTrue(!rays(h,caster).isEmpty()&&rays(h,caster).stream().allMatch(EffectResources::managed),"Native curved ray entities inherit the paid context");h.assertTrue(mana.get()<initial,"Channel pays repeated native upkeep");});
  h.runAfterDelay(48,()->{h.assertTrue(target.getHealth()<200,"Native ray collision eventually deals damage");mana.set(0);});
  h.runAfterDelay(65,()->{h.assertTrue(!CastSessions.isCasting(caster),"Empty mana stops the channel");h.succeed();});
 }
 public static void rayAllyHeading(GameTestHelper h){
  var caster=cow(h,1,1);var actor=cow(h,4,4);var target=cow(h,13,4);ApprenticeFireCases.ally(h,caster,actor);
  caster.setPos(caster.position().add(0,160,0));actor.setPos(actor.position().add(0,160,0));target.setPos(target.position().add(0,160,0));face(caster);actor.setYRot(90);actor.setYHeadRot(-90);ApprenticeFireCases.tough(target);
  var glyph=(BridgeGlyph)part("lock_on_ray");var cast=context(h,caster,new Spell(MethodSelf.INSTANCE,glyph),new AtomicInteger(10000));var ctx=new Resolution(h.getLevel(),CastContext.of(cast,new EntityHitResult(actor),null),SpellRegistry.getSpell(glyph.definition().spellId()),glyph.definition(),new SpellStats.Builder().build()).withExecutor(actor);
  var anchor=dev.arsconflux.api.execution.ExecutionAnchor.entity(actor,dev.arsconflux.api.execution.ExecutionAnchor.Basis.EYES,Vec3.ZERO);
  var driver=new HolyChannelExecution(ctx,anchor,HolyChannelAdapter.Kind.RAY,target,80);h.assertTrue(driver.prepare(),"Ally channel prepared");var plan=new CastPlan(glyph.getRegistryName(),glyph.definition().spellId(),1,200,new CastModifiers(0,1),80);
  var session=new CastSession(h.getLevel(),ctx.context(),plan,()->new CastAim(actor.getEyePosition(),dev.arsconflux.api.execution.ExecutionAnchor.viewDirection(actor),target.getUUID()),driver,ignored->{});h.assertTrue(CastSessions.start(session),"Ally channel started");
  h.runAfterDelay(23,()->{var list=rays(h,caster);h.assertTrue(!list.isEmpty()&&list.stream().allMatch(e->e.getOwner()==caster),"Ally ray preserves payer damage ownership; session="+session.state()+", rays="+h.getLevel().getEntitiesOfClass(LockOnRayLaserEntity.class,actor.getBoundingBox().inflate(40)).stream().map(e->"owner="+e.getOwner()).toList());h.assertTrue(list.stream().anyMatch(e->e.position().distanceTo(actor.getEyePosition())<5),"Native ray originates at actual ally");actor.discard();});
  h.runAfterDelay(25,()->{h.assertTrue(!session.active(),"Lost ally ends isolated channel");h.succeed();});
 }
 public static void rayPosition(GameTestHelper h){
  var caster=cow(h,1,1);var target=cow(h,12,4);caster.setPos(caster.position().add(0,240,0));target.setPos(target.position().add(0,240,0));face(caster);ApprenticeFireCases.tough(target);
  var point=h.absoluteVec(new Vec3(6,4,4.5)).add(0,240,0);var glyph=(BridgeGlyph)part("lock_on_ray");var hit=new BlockHitResult(point,net.minecraft.core.Direction.EAST,net.minecraft.core.BlockPos.containing(point),false);
  var cast=context(h,caster,new Spell(MethodTouch.INSTANCE,glyph),new AtomicInteger(10000));var ctx=new Resolution(h.getLevel(),CastContext.of(cast,hit,null),SpellRegistry.getSpell(glyph.definition().spellId()),glyph.definition(),new SpellStats.Builder().build()).withExecutor(null);
  var anchor=dev.arsconflux.api.execution.ExecutionAnchor.position(point,new Vec3(1,0,0));var driver=new HolyChannelExecution(ctx,anchor,HolyChannelAdapter.Kind.RAY,target,65);h.assertTrue(driver.prepare(),"Position channel prepared");
  var plan=new CastPlan(glyph.getRegistryName(),glyph.definition().spellId(),1,200,new CastModifiers(0,1),65);var session=new CastSession(h.getLevel(),ctx.context(),plan,()->new CastAim(point,new Vec3(1,0,0),null),driver,ignored->{});h.assertTrue(CastSessions.start(session),"Fixed point native channel starts");
  h.runAfterDelay(20,()->{h.assertTrue(rays(h,caster).stream().anyMatch(e->e.position().distanceTo(point)<5),"Fixed-origin ray is emitted at the selected point");});
  h.runAfterDelay(45,()->{h.assertTrue(target.getHealth()<200,"Position-emitted native rays hit target");session.finish(CastSession.EndReason.COMPLETED);h.succeed();});
 }
}
