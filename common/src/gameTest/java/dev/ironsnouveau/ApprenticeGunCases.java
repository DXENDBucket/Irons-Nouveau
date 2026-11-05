package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.glyph.BridgeGlyph;
import dev.ironsnouveau.mixin.ApprenticeCommenceFireAccess;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.spell.quickarms.QuickArmsHandgunEntity;
import jp.aquafactory.apprenticecodex.spell.commencefire.CommenceFireRifleEntity;
import jp.aquafactory.apprenticecodex.spell.breachingenemy.BreachingEnemyShotgunEntity;
import jp.aquafactory.apprenticecodex.spell.bulletstream.BulletStreamMinigunEntity;
import jp.aquafactory.apprenticecodex.spell.dualacrobat.DualAcrobatSmgEntity;
import jp.aquafactory.apprenticecodex.spell.flyswatter.*;
import jp.aquafactory.apprenticecodex.spell.fieldoverseer.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class ApprenticeGunCases {
    static void tough(LivingEntity e){ApprenticeFireCases.tough(e);}
    static void apply(GameTestHelper h,LivingEntity caster,String id,HitResult hit,AtomicInteger mana){ApprenticeFireCases.apply(h,caster,id,hit,mana);}
    static void face(LivingEntity e){e.setYRot(-90);e.setYHeadRot(-90);e.setXRot(0);}
    static <T extends Entity> List<T> near(GameTestHelper h,Class<T> type,Entity center){return h.getLevel().getEntitiesOfClass(type,center.getBoundingBox().inflate(5));}
    public static void registration(GameTestHelper h){
        for(var id:List.of("quick_arms","quick_arms_shot","commence_fire","commence_fire_shot","breaching_enemy","bullet_stream","dual_acrobat","fly_swatter","field_overseer")){
            var glyph=part(id);h.assertTrue(glyph!=null,"Manual glyph "+id);
            h.assertTrue(net.minecraft.core.registries.BuiltInRegistries.ITEM.containsKey(glyph.getRegistryName()),"Registered glyph item "+id);
            h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Real scroll recipe "+id);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints "+id);
        }h.succeed();
    }
    public static void pointPricing(GameTestHelper h){
        var caster=cow(h,2,2);var mana=new AtomicInteger(10000);
        for(var name:List.of("quick_arms","commence_fire")){
            var full=(BridgeGlyph)part(name);var shot=(BridgeGlyph)part(name+"_shot");var spell=SpellRegistry.getSpell(full.definition().spellId());
            int count=name.equals("quick_arms")?7:6;int expected=(spell.getManaCost(1)+count-1)/count;
            var ctx=context(h,caster,new Spell(MethodSelf.INSTANCE,shot),mana);
            h.assertTrue(shot.firstCharge(ctx,List.of()).amount()==expected,"Single-shot quote "+name);
            h.assertTrue(full.firstCharge(ctx,List.of()).amount()==spell.getManaCost(1),"Full volley quote "+name);
            h.assertTrue(ChantTiming.occurrences(new Spell(MethodSelf.INSTANCE,shot),caster).stream().mapToInt(Integer::intValue).sum()==RecastCooldowns.perShot(spell.getEffectiveCastTime(1,caster),count),"Single-shot chant matches reduced expression "+name);
            h.assertTrue(RecastCooldowns.occurrences(List.of(new Spell(MethodSelf.INSTANCE,full),new Spell(MethodSelf.INSTANCE,shot)),caster).get(spell)==1,"Shared full-volley cooldown "+name);
            int before=mana.get();apply(h,caster,name+"_shot",new EntityHitResult(caster),mana);
            h.assertTrue(mana.get()==before-expected,"Actual point-shot debit matches quote "+name+" before="+before+" after="+mana.get()+" expected="+expected);
        }h.succeed();
    }
    public static void quickBurst(GameTestHelper h){
        var caster=cow(h,2,4);face(caster);var target=cow(h,6,4);tough(target);var mana=new AtomicInteger(10000);
        apply(h,caster,"quick_arms",new EntityHitResult(caster),mana);var guns=near(h,QuickArmsHandgunEntity.class,caster);h.assertTrue(guns.size()==1,"Native handgun exists");var gun=guns.get(0);
        int paid=mana.get();h.runAfterDelay(3,()->h.assertTrue(target.getHealth()==200,"Native first-shot standby retained"));
        h.runAfterDelay(17,()->{h.assertTrue(target.getHealth()<196,"Full sequence keeps firing beyond first shot");h.assertTrue(mana.get()==paid,"Full magazine does not pay full price each shot");});
        h.runAfterDelay(50,()->{h.assertTrue(gun.isRemoved(),"Completed handgun sequence cleans up");h.succeed();});
    }
    public static void rifleHeadshot(GameTestHelper h){
        var caster=cow(h,2,4);var target=h.spawn(EntityType.ZOMBIE,7,3,4);target.setNoAi(true);target.setNoGravity(true);tough(target);
        var delta=target.getEyePosition().subtract(caster.getEyePosition());face(caster);caster.setXRot((float)-Math.toDegrees(Math.atan2(delta.y,delta.horizontalDistance())));
        var mana=new AtomicInteger(10000);apply(h,caster,"commence_fire_shot",new EntityHitResult(caster),mana);
        var nativeSpell=SpellRegistry.getSpell(Locations.id("apprenticecodex:commence_fire"));float base=((ApprenticeCommenceFireAccess)nativeSpell).ironsNouveau$damage(1,caster);
        h.assertTrue(200-target.getHealth()>base*1.9,"Native rifle headshot multiplier retained");
        var gun=near(h,CommenceFireRifleEntity.class,caster).get(0);h.assertTrue(gun.getRecoilTick()==8,"Native recoil sync retained");
        h.runAfterDelay(15,()->{h.assertTrue(gun.isRemoved(),"Single rifle cleans up");h.succeed();});
    }
    public static void shotgun(GameTestHelper h){
        var caster=cow(h,2,4);face(caster);var target=cow(h,4,4);tough(target);var mana=new AtomicInteger(10000);
        apply(h,caster,"breaching_enemy",new EntityHitResult(target),mana);h.assertTrue(mana.get()==10000,"Hostile shotgun execution rejected unpaid");
        apply(h,caster,"breaching_enemy",new EntityHitResult(caster),mana);
        h.assertTrue(200-target.getHealth()>3,"Native pellets combine into one substantial damage event");
        var gun=near(h,BreachingEnemyShotgunEntity.class,caster).get(0);h.assertTrue(gun.getIsReleased()&&gun.getRecoilTick()==10,"Native shotgun recoil and release flags");
        h.runAfterDelay(17,()->{h.assertTrue(gun.isRemoved(),"Shotgun tail cleans up");h.succeed();});
    }
    public static void dualAlly(GameTestHelper h){
        var caster=cow(h,1,1);var actor=cow(h,3,4);var target=cow(h,7,4);tough(target);ApprenticeFireCases.ally(h,caster,actor);
        actor.setYRot(90);actor.setYHeadRot(-90);var original=caster.position();var mana=new AtomicInteger(10000);
        apply(h,caster,"dual_acrobat",new EntityHitResult(actor),mana);var gun=near(h,DualAcrobatSmgEntity.class,actor).get(0);
        h.runAfterDelay(5,()->{h.assertTrue(target.getHealth()==200&&gun.getStartupTicksRemaining()>0,"Native dual startup retained");});
        h.runAfterDelay(16,()->{h.assertTrue(target.getHealth()<200,"Ally head direction determines actual hitscan");h.assertTrue(gun.getRenderedSidePosition(true).distanceTo(gun.getRenderedSidePosition(false))>1.3,"Native dual-gun formation retained");h.assertTrue(caster.position().distanceToSqr(original)<.001,"Payer never moves");actor.setYHeadRot(90);});
        h.runAfterDelay(22,()->{h.assertTrue(Math.abs(gun.getYRot()-90)<5,"Channel follows changed ally heading");actor.discard();});
        h.runAfterDelay(27,()->{h.assertTrue(gun.isRemoved(),"Executor loss cleans up guns");h.succeed();});
    }
    public static void minigunPoint(GameTestHelper h){
        var caster=cow(h,1,1);face(caster);var target=cow(h,7,4);tough(target);var mana=new AtomicInteger(10000);
        var point=h.absoluteVec(new Vec3(3,4,4.5));var hit=new BlockHitResult(point,Direction.EAST,BlockPos.containing(point),false);
        apply(h,caster,"bullet_stream",hit,mana);
        var guns=h.getLevel().getEntitiesOfClass(BulletStreamMinigunEntity.class,new AABB(point,point).inflate(1));h.assertTrue(guns.size()==1,"Native minigun at point");var gun=guns.get(0);int paid=mana.get();
        h.runAfterDelay(30,()->h.assertTrue(target.getHealth()==200,"Native 40-tick spin-up retained"));
        h.runAfterDelay(46,()->{h.assertTrue(target.getHealth()<200&&gun.getIsRecoilTick(),"Native point minigun fires after spin-up");h.assertTrue(mana.get()<paid,"Continuous upkeep charged");mana.set(0);});
        h.runAfterDelay(55,()->h.assertTrue(gun.isSpinningDown()||gun.isRemoved(),"Empty mana enters native spin-down without firing"));
        h.runAfterDelay(69,()->{h.assertTrue(gun.isRemoved(),"Native spin-down finishes");h.succeed();});
    }
    public static void missiles(GameTestHelper h){
        for(int x=1;x<=13;x++)for(int z=1;z<=10;z++)for(int y=8;y<=15;y++)h.setBlock(new BlockPos(x,y,z),Blocks.AIR);
        var caster=cow(h,2,4);face(caster);var target=cow(h,8,4);target.setPos(target.position().add(0,10,0));tough(target);var mana=new AtomicInteger(10000);
        apply(h,caster,"fly_swatter",new EntityHitResult(target),mana);var launcher=near(h,FlySwatterLauncherEntity.class,caster).get(0);
        h.assertTrue(launcher.getLockOnCount()==4,"Level-one native four locks");
        h.runAfterDelay(9,()->h.assertTrue(launcher.getXRot()<-40,"Native elevated-launch transition retained"));
        h.runAfterDelay(14,()->{
            var shots=h.getLevel().getEntitiesOfClass(FlySwatterProjectileEntity.class,caster.getBoundingBox().inflate(30));
            h.assertTrue(!shots.isEmpty()&&shots.stream().allMatch(e->e.getOwner()==caster&&EffectResources.managed(e)&&e.getArrivalTicks()>0),"Original homing trajectory and child attribution");
        });
        h.runAfterDelay(78,()->{h.assertTrue(target.getHealth()<200,"Native missiles eventually hit");h.assertTrue(launcher.isRemoved(),"Native launcher releases after salvo");h.succeed();});
    }
    public static void fieldOverseer(GameTestHelper h){
        var caster=cow(h,2,5);var target=h.spawn(EntityType.ZOMBIE,8,3,5);target.setNoAi(true);target.setNoGravity(true);tough(target);target.setTarget((LivingEntity)caster);
        var floor=new BlockPos(4,2,5);h.setBlock(floor,Blocks.STONE);var abs=h.absolutePos(floor);var hit=new BlockHitResult(abs.getCenter().add(0,.5,0),Direction.UP,abs,false);var mana=new AtomicInteger(10000);
        apply(h,caster,"field_overseer",hit,mana);var staff=near(h,FieldOverseerStaffEntity.class,caster).get(0);int paid=mana.get();
        h.assertTrue(staff.getCurrentMana()==staff.getMaxStaffMana(),"Native device begins with five internal attacks");
        h.assertTrue(FieldOverseerManager.validate(staff)==FieldOverseerManager.ValidationResult.ACTIVE,"Managed native device does not require an Iron book recast");
        h.runAfterDelay(58,()->{
            h.assertTrue(target.getHealth()<200,"Native autonomous turret attacks");
            h.assertTrue(mana.get()<paid&&staff.getCurrentMana()>0,"Native internal store refills from the original selected resource account");
            var tag=new net.minecraft.nbt.CompoundTag();staff.saveWithoutId(tag);h.assertTrue(tag.toString().contains("irons_nouveau_lease")&&tag.contains("ExpirationGameTime"),"Native lifetime and managed ownership persist together "+tag);
            var loaded=new FieldOverseerStaffEntity(jp.aquafactory.apprenticecodex.registry.EntityRegistry.FIELD_OVERSEER_STAFF.get(),h.getLevel());loaded.load(tag);
            h.assertTrue(EffectResources.managed(loaded)&&FieldOverseerManager.validate(loaded)==FieldOverseerManager.ValidationResult.ACTIVE,"Reloaded native device keeps its lease without requiring a book recast");caster.discard();
        });
        h.runAfterDelay(65,()->{h.assertTrue(staff.isRemoved(),"Lost owner clears device");h.succeed();});
    }
}
