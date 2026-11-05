package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.glyph.*;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.spell.lightningarrow.LightningArrowEntity;
import jp.aquafactory.apprenticecodex.spell.skyedge.SkyEdgeProjectileEntity;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class ApprenticeLightningCases {
    static void tough(LivingEntity e){ApprenticeFireCases.tough(e);}
    static void apply(GameTestHelper h,LivingEntity caster,String name,HitResult hit,AtomicInteger mana){ApprenticeFireCases.apply(h,caster,name,hit,mana);}
    static void face(LivingEntity e){e.setYRot(-90);e.setYHeadRot(-90);e.setXRot(0);}
    public static void registration(GameTestHelper h){
        for(var name:List.of("lightning_arrow","shock","shiden","sky_edge","sky_edge_projectile")){
            var glyph=part(name);h.assertTrue(glyph!=null,"Registered "+name);
            h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Real recipe "+name);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"Instinct hints "+name);
        }h.succeed();
    }
    public static void shock(GameTestHelper h){
        var caster=cow(h,1,1);var victim=cow(h,6,6);tough(victim);var mana=new AtomicInteger(10000);
        apply(h,caster,"shock",new EntityHitResult(victim),mana);
        h.assertTrue(victim.getHealth()<200,"Selected entity damaged independently of caster look");
        var bolts=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.shock.ShockBoltEntity.class,caster.getBoundingBox().inflate(2));
        h.assertTrue(bolts.size()==1&&bolts.get(0).hasImpact(),"Native arc includes impact particles flag");
        h.assertTrue(bolts.get(0).getEndPosition().distanceTo(new Vec3((float)victim.getX(),(float)victim.getY(),(float)victim.getZ()))<.01,"Native synced bolt endpoint is actual selection");
        int paid=mana.get();apply(h,caster,"shock",new EntityHitResult(caster),mana);h.assertTrue(mana.get()==paid,"Allied endpoint rejected unpaid");
        h.runAfterDelay(12,()->{h.assertTrue(bolts.get(0).isRemoved(),"Native arc expires");h.succeed();});
    }
    public static void shiden(GameTestHelper h){
        var caster=cow(h,1,1);var actor=cow(h,3,4);var open=cow(h,5,4);var covered=cow(h,7,4);tough(open);tough(covered);
        ApprenticeFireCases.ally(h,caster,actor);actor.setYRot(90);actor.setYHeadRot(-90);
        for(int y=2;y<=5;y++)for(int z=3;z<=5;z++)h.setBlock(new BlockPos(6,y,z),Blocks.STONE);
        var mana=new AtomicInteger(10000);apply(h,caster,"shiden",new EntityHitResult(open),mana);
        h.assertTrue(mana.get()==10000,"Enemy cannot execute Shiden");
        var before=actor.position();apply(h,caster,"shiden",new EntityHitResult(actor),mana);
        var blades=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.shiden.ShidenKatanaEntity.class,actor.getBoundingBox().inflate(3));
        h.assertTrue(blades.size()==1&&blades.get(0).getOwner()==caster,"Native katana belongs to caster at ally");var blade=blades.get(0);
        h.runAfterDelay(4,()->{
            h.assertTrue(open.getHealth()<200&&covered.getHealth()<200,"Native slash damages both open and covered enemy");
            h.assertTrue(200-covered.getHealth()<200-open.getHealth(),"Native penetration uses reduced damage");
            h.assertTrue(Math.abs(blade.getYRot()+90)<1&&blade.isTrailActive(),"Native trail uses ally head direction");
            h.assertTrue(actor.position().distanceToSqr(before)<.001,"Shiden does not invent a dash");
        });
        h.runAfterDelay(15,()->{h.assertTrue(blade.isRemoved(),"Native sword animation cleans up");h.succeed();});
    }
    public static void skyVolley(GameTestHelper h){
        var caster=cow(h,4,4);face(caster);var mana=new AtomicInteger(10000);
        apply(h,caster,"sky_edge",new EntityHitResult(caster),mana);
        var swords=h.getLevel().getEntitiesOfClass(SkyEdgeProjectileEntity.class,caster.getBoundingBox().inflate(4));
        h.assertTrue(swords.size()==4&&swords.stream().allMatch(e->e.getOwner()==caster&&EffectResources.managed(e)),"Four native level-one swords have owner and lease");
        var starts=swords.stream().map(Entity::position).toList();
        h.runAfterDelay(7,()->{for(int i=0;i<swords.size();i++)h.assertTrue(swords.get(i).position().distanceToSqr(starts.get(i))<.001,"Native pre-launch delay retained");});
        h.runAfterDelay(20,()->{h.assertTrue(swords.stream().anyMatch(e->e.isRemoved()||e.getX()>caster.getX()+4),"Native swords launch after standby");h.succeed();});
    }
    public static void pricing(GameTestHelper h){
        var caster=cow(h,2,2);var form=(NativeFormAugment)part("sky_edge_projectile");var nativeSpell=SpellRegistry.getSpell(form.spellId());
        var mana=new AtomicInteger(10000);var recipe=new Spell(MethodProjectile.INSTANCE,form);var ctx=context(h,caster,recipe,mana);
        h.assertTrue(form.initialCharge(ctx,List.of()).amount()==(nativeSpell.getManaCost(1)+3)/4,"Single sword quote is quarter-volley");
        h.assertTrue(ChantTiming.occurrences(recipe,caster).get(0)==(nativeSpell.getEffectiveCastTime(1,caster)+3)/4,"Single sword wind-up quarter-volley");
        h.assertTrue(RecastCooldowns.occurrences(List.of(new Spell(MethodSelf.INSTANCE,part("sky_edge")),recipe),caster).get(nativeSpell)==1,"Mixed full volley retains longest native cooldown");
        var resolver=new SpellResolver(ctx);int upfront=resolver.getResolveCost();resolver.onCast(ItemStack.EMPTY,h.getLevel());
        h.assertTrue(mana.get()==10000-upfront-(nativeSpell.getManaCost(1)+3)/4,"Quote matches actual single-shot spending");h.succeed();
    }
    static AbstractEffect probe(AtomicInteger hits){return new AbstractEffect(Locations.id("irons_nouveau_test:lightning_probe"),"Probe"){
        public void onResolve(HitResult hit,net.minecraft.world.level.Level world,LivingEntity caster,SpellStats stats,SpellContext ctx,SpellResolver resolver){if(hit instanceof EntityHitResult)hits.incrementAndGet();}
        public int getDefaultManaCost(){return 0;}public SpellTier defaultTier(){return SpellTier.ONE;}public boolean isEnabled(){return true;}
        protected Set<AbstractAugment> getCompatibleAugments(){return Set.of();}
    };}
    public static void arrowPiercing(GameTestHelper h){
        var caster=cow(h,1,4);face(caster);var one=cow(h,4,4);var two=cow(h,7,4);tough(one);tough(two);var hits=new AtomicInteger();
        new SpellResolver(context(h,caster,new Spell(MethodProjectile.INSTANCE,part("lightning_arrow"),probe(hits)),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
        var arrows=h.getLevel().getEntitiesOfClass(LightningArrowEntity.class,caster.getBoundingBox().inflate(3));h.assertTrue(arrows.size()==1,"One original lightning arrow");var arrow=arrows.get(0);
        h.runAfterDelay(5,()->{h.assertTrue(one.getHealth()<200&&two.getHealth()<200,"Native arrow pierces both enemies");h.assertTrue(hits.get()==2,"Each successful native contact resumes effects");});
        h.runAfterDelay(21,()->{h.assertTrue(arrow.isRemoved(),"Native range and four-tick tail cleanup");h.succeed();});
    }
    public static void arrowFailedDamage(GameTestHelper h){
        var caster=cow(h,1,4);face(caster);var target=cow(h,5,4);target.setInvulnerable(true);var hits=new AtomicInteger();
        new SpellResolver(context(h,caster,new Spell(MethodProjectile.INSTANCE,part("lightning_arrow"),probe(hits)),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
        h.runAfterDelay(5,()->{h.assertTrue(hits.get()==0,"Failed native damage cannot resume Ars effect");h.succeed();});
    }
    public static void arrowOrbit(GameTestHelper h){
        var caster=cow(h,4,4);var form=part("lightning_arrow");
        new SpellResolver(context(h,caster,new Spell(MethodSelf.INSTANCE,com.hollingsworth.arsnouveau.common.spell.effect.EffectOrbit.INSTANCE,form),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
        var arrows=h.getLevel().getEntitiesOfClass(LightningArrowEntity.class,caster.getBoundingBox().inflate(8));h.assertTrue(!arrows.isEmpty(),"Native arrow replaces orbit");var arrow=arrows.get(0);var state=(LightningArrowState)(Object)arrow;
        h.runAfterDelay(6,()->{
            h.assertTrue(state.ironsNouveau$arsDriven()&&state.confluxTrajectory()!=null,"Ars alone drives orbit");
            h.assertTrue(arrow.flight().point(arrow.traveledDistance()).distanceTo(arrow.position())<.01,"Native analytic visual head matches actual orbit position");
            state.ironsNouveau$hit(new BlockHitResult(arrow.position(),Direction.UP,arrow.blockPosition(),false));state.ironsNouveau$arsDriven(false);
        });
        h.runAfterDelay(8,()->h.assertTrue(arrow.stopped()&&!arrow.isRemoved(),"Native stopped trail survives impact"));
        h.runAfterDelay(14,()->{h.assertTrue(arrow.isRemoved(),"Native stopped tail cleans up");h.succeed();});
    }
    public static void arrowTrajectoryWall(GameTestHelper h){
        var caster=cow(h,1,4);face(caster);var origin=h.absoluteVec(new Vec3(2,4,4));
        for(int y=3;y<=5;y++)for(int z=3;z<=5;z++)h.setBlock(new BlockPos(5,y,z),Blocks.STONE);
        var form=part("lightning_arrow");var ctx=context(h,caster,new Spell(MethodProjectile.INSTANCE,form),new AtomicInteger(10000));
        var carrier=new com.hollingsworth.arsnouveau.common.entity.EntityProjectileSpell(h.getLevel(),new SpellResolver(ctx));
        carrier.setOwner(caster);carrier.setPos(origin);carrier.setDeltaMovement(.75,0,0);
        var driver=new LightningProjectileExecution(h.getLevel(),true).withTrajectory(carrier);
        var plan=new CastPlan(form.getRegistryName(),Locations.id("apprenticecodex:lightning_arrow"),1,1000,new CastModifiers(0,1),100);
        var blocks=new AtomicInteger();
        var session=new CastSession(h.getLevel(),dev.arsconflux.api.context.CastContext.of(ctx,null,null),plan,
                AimSource.fixed(new CastAim(origin,new Vec3(1,0,0),null)),driver,hit->{if(hit instanceof BlockHitResult)blocks.incrementAndGet();});
        h.assertTrue(CastSessions.start(session),"Explicit Ars trajectory starts");
        var arrows=h.getLevel().getEntitiesOfClass(LightningArrowEntity.class,new AABB(origin,origin).inflate(1));h.assertTrue(arrows.size()==1,"One native visual");var arrow=arrows.get(0);
        h.runAfterDelay(6,()->{
            h.assertTrue(arrow.stopped()&&!arrow.isRemoved()&&blocks.get()==1,"Actual trajectory wall hit stops once and keeps tail");
            h.assertTrue(arrow.flight().point(arrow.traveledDistance()).distanceTo(arrow.position())<.01,"Stopped visual head matches actual wall impact");
            h.assertTrue(Math.abs(arrow.getX()-h.absoluteVec(new Vec3(5,4,4)).x)<.01,"Stopped at the collision face");
        });
        h.runAfterDelay(12,()->{h.assertTrue(arrow.isRemoved(),"Wall-hit tail cleans up");h.succeed();});
    }
    public static void skySingle(GameTestHelper h){
        var caster=cow(h,1,4);face(caster);var target=cow(h,6,4);tough(target);var hits=new AtomicInteger();
        new SpellResolver(context(h,caster,new Spell(MethodProjectile.INSTANCE,part("sky_edge_projectile"),probe(hits)),new AtomicInteger(10000))).onCast(ItemStack.EMPTY,h.getLevel());
        h.runAfterDelay(8,()->{h.assertTrue(target.getHealth()<200&&hits.get()==1,"Single native sword damage and one successful continuation");h.succeed();});
    }
}
