package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import java.util.concurrent.atomic.AtomicInteger;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.arsconflux.api.context.CastContext;
import dev.arsconflux.api.resource.ResourceAccount;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.glyph.NativeFormAugment;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.item.flask.AbstractPotionFlaskItem;
import jp.aquafactory.apprenticecodex.registry.ItemRegistry;
import jp.aquafactory.apprenticecodex.spell.compoundphial.CompoundPhialProjectileEntity;
import jp.aquafactory.apprenticecodex.spell.extract.ExtractPotionProjectileEntity;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("irons_nouveau_apprentice_alchemy") @PrefixGameTestTemplate(false)
public final class ApprenticeAlchemyGameTests {
    private static ItemStack flask(ItemStack potion,int doses) {
        return AbstractPotionFlaskItem.copyWithAddedDoses(ItemRegistry.ALCHEMISTS_FLASK.get().getDefaultInstance(),potion,doses);
    }
    private static CastSession launchExtract(GameTestHelper h,LivingEntity caster,AtomicInteger balance,AtomicInteger continuations) {
        var spell=SpellRegistry.getSpell(Locations.id("apprenticecodex:extract"));
        var account=new ResourceAccount(){public Object reservationKey(){return balance;}public boolean canSpend(int n){return balance.get()>=n;}public void spend(int n){balance.addAndGet(-n);}};
        var frame=CastContext.detached(caster,null,account);
        var plan=new CastPlan(part("extract_projectile").getRegistryName(),spell.getSpellResource(),1,spell.getSpellPower(1,caster),new CastModifiers(0,1),100);
        var session=new CastSession(h.getLevel(),frame,plan,AimSource.fixed(new CastAim(caster.getEyePosition(),new Vec3(1,0,0),null)),
                new AlchemyProjectileExecution(h.getLevel(),true),hit->continuations.incrementAndGet()).billing(new TriggerMana(caster,null,account),false);
        h.assertTrue(CastSessions.start(session),"Native dose projectile starts");return session;
    }

    @GameTest(template="empty") public static void recipesAndMaterialSource(GameTestHelper h) {
        for(var id:java.util.List.of("compound_phial","extract","extract_projectile")) {
            var glyph=part(id);h.assertTrue(glyph!=null&&h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Real recipe: "+id);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints: "+id);
        }
        var recipes=new java.util.HashMap<net.minecraft.resources.ResourceLocation,com.google.gson.JsonElement>();dev.ironsnouveau.compat.NativeGlyphResources.recipes(recipes);
        h.assertTrue(recipes.get(part("extract").getRegistryName()).toString().contains("alchemists_flask"),"Equipment spell uses its flask, not an unobtainable scroll");
        h.assertTrue(part("compound_phial") instanceof NativeFormAugment,"Compound phial replaces projectiles");h.succeed();
    }

    @GameTest(template="empty") public static void nativePhialDamageAndSuccessfulContinuation(GameTestHelper h) {
        var caster=cow(h,2,2);caster.setYRot(-90);caster.setYHeadRot(-90);var enemy=cow(h,7,2);tough(enemy);var friend=cow(h,7,3);ally(h,caster,friend);
        var mana=new AtomicInteger(10000);var hits=new AtomicInteger();
        var probe=new AbstractEffect(Locations.id("irons_nouveau_test:phial_probe"),"Probe") {
            public void onResolve(HitResult hit,net.minecraft.world.level.Level world,LivingEntity owner,SpellStats stats,SpellContext context,SpellResolver resolver){if(hit instanceof EntityHitResult e&&e.getEntity()==enemy)hits.incrementAndGet();}
            public int getDefaultManaCost(){return 0;}public SpellTier defaultTier(){return SpellTier.ONE;}public boolean isEnabled(){return true;}
            protected java.util.Set<AbstractAugment> getCompatibleAugments(){return java.util.Set.of();}
        };
        new SpellResolver(context(h,caster,new Spell(MethodProjectile.INSTANCE,part("compound_phial"),probe),mana)).onCast(ItemStack.EMPTY,h.getLevel());
        h.runAfterDelay(14,()->{
            h.assertTrue(enemy.getHealth()<200&&friend.getHealth()==friend.getMaxHealth(),"Native splash hurts enemies and protects Core allies");
            h.assertTrue(hits.get()==1&&mana.get()<10000,"Successful native hit continues once and is charged");h.succeed();
        });
    }

    @GameTest(template="empty") public static void nativePhialFailedDamageDoesNotContinue(GameTestHelper h) {
        var caster=cow(h,2,2);var enemy=cow(h,6,2);tough(enemy);enemy.setInvulnerable(true);var hits=new AtomicInteger();var balance=new AtomicInteger(10000);
        var id=Locations.id("apprenticecodex:compound_phial");var spell=SpellRegistry.getSpell(id);
        var account=new ResourceAccount(){public Object reservationKey(){return balance;}public boolean canSpend(int n){return true;}public void spend(int n){balance.addAndGet(-n);}};
        var session=new CastSession(h.getLevel(),CastContext.detached(caster,null,account),new CastPlan(part("compound_phial").getRegistryName(),id,1,spell.getSpellPower(1,caster),new CastModifiers(0,1),50),
                AimSource.fixed(new CastAim(caster.getEyePosition(),new Vec3(1,0,0),null)),new AlchemyProjectileExecution(h.getLevel(),false),hit->hits.incrementAndGet()).billing(new TriggerMana(caster,null,account),false);
        h.assertTrue(CastSessions.start(session),"Native phial created");
        var phial=h.getLevel().getEntitiesOfClass(CompoundPhialProjectileEntity.class,caster.getBoundingBox().inflate(2)).get(0);
        ((AlchemyProjectileState)phial).ironsNouveau$hit(new EntityHitResult(enemy));
        h.assertTrue(phial.isRemoved()&&hits.get()==0&&enemy.getHealth()==200,"Full native burst occurs but rejected damage cannot authorize continuation");h.succeed();
    }

    @GameTest(template="empty") public static void extractionPriorityHealingAndEmptyRefund(GameTestHelper h) {
        var caster=cow(h,1,1);var target=cow(h,5,5);target.setHealth(2);var balance=new AtomicInteger(10000);
        caster.setItemInHand(InteractionHand.MAIN_HAND,flask(PotionContents.createItemStack(Items.SPLASH_POTION,Potions.HEALING),2));
        caster.setItemInHand(InteractionHand.OFF_HAND,flask(PotionContents.createItemStack(Items.SPLASH_POTION,Potions.POISON),5));
        apply(h,caster,"extract",new EntityHitResult(target),balance);
        h.assertTrue(target.getHealth()>2,"Native instant healing applied at selected entity");
        h.assertTrue(AbstractPotionFlaskItem.getStoredDoseCount(caster.getMainHandItem())==1&&AbstractPotionFlaskItem.getStoredDoseCount(caster.getOffhandItem())==5,"Main hand has native priority and consumes once");
        caster.setItemInHand(InteractionHand.MAIN_HAND,ItemStack.EMPTY);caster.setItemInHand(InteractionHand.OFF_HAND,ItemStack.EMPTY);int paid=balance.get();
        apply(h,caster,"extract",new EntityHitResult(target),balance);h.assertTrue(balance.get()==paid,"Missing dose fails without mana payment");h.succeed();
    }

    @GameTest(template="empty") public static void mismatchedDoseAndNativeLingeringCloud(GameTestHelper h) {
        var caster=cow(h,1,1);var target=cow(h,5,5);target.setHealth(2);var balance=new AtomicInteger(10000);
        var regular=flask(PotionContents.createItemStack(Items.POTION,Potions.HEALING),3);
        int cost=AbstractPotionFlaskItem.getStoredDoseConsumptionCount(regular);h.assertTrue(cost==2,"Native flask mismatch consumes two doses");caster.setItemInHand(InteractionHand.OFF_HAND,regular);
        apply(h,caster,"extract",new EntityHitResult(target),balance);h.assertTrue(AbstractPotionFlaskItem.getStoredDoseCount(caster.getOffhandItem())==3-cost,"Native mismatch amount retained");
        caster.setItemInHand(InteractionHand.OFF_HAND,flask(PotionContents.createItemStack(Items.LINGERING_POTION,Potions.SWIFTNESS),2));
        var pos=h.absolutePos(new BlockPos(6,2,6));h.getLevel().setBlockAndUpdate(pos,net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        apply(h,caster,"extract",new BlockHitResult(pos.getCenter().add(0,.5,0),Direction.UP,pos,false),balance);
        var clouds=h.getLevel().getEntitiesOfClass(AreaEffectCloud.class,new AABB(pos).inflate(4));
        h.assertTrue(clouds.size()==1&&clouds.get(0).getOwner()==caster,"Native lingering cloud retains its original owner");
        h.assertTrue(dev.arsconflux.api.damage.NativeSpellDamage.context(clouds.get(0)).caster()==caster,"Lingering child inherits Conflux damage context");
        var hits=new AtomicInteger();launchExtract(h,caster,balance,hits);
        var potion=h.getLevel().getEntitiesOfClass(ExtractPotionProjectileEntity.class,caster.getBoundingBox().inflate(2)).get(0);
        java.util.function.Consumer<net.neoforged.neoforge.event.entity.EntityJoinLevelEvent> denyCloud=event->{
            if(event.getEntity() instanceof AreaEffectCloud cloud&&cloud.getOwner()==caster)event.setCanceled(true);
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(denyCloud);
        try { ((AlchemyProjectileState)potion).ironsNouveau$hit(new BlockHitResult(pos.getCenter().add(0,.5,0),Direction.UP,pos,false)); }
        finally { net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(denyCloud); }
        h.assertTrue(potion.isRemoved()&&hits.get()==0,"Rejected lingering-cloud creation cannot authorize a block continuation");h.succeed();
    }

    @GameTest(template="empty") public static void extractedStatusContinuationAndNoDuplicateDose(GameTestHelper h) {
        var caster=cow(h,1,1);var target=cow(h,5,5);var balance=new AtomicInteger(10000);var hits=new AtomicInteger();
        caster.setItemInHand(InteractionHand.OFF_HAND,flask(PotionContents.createItemStack(Items.SPLASH_POTION,Potions.SWIFTNESS),3));
        launchExtract(h,caster,balance,hits);
        var potion=h.getLevel().getEntitiesOfClass(ExtractPotionProjectileEntity.class,caster.getBoundingBox().inflate(2)).get(0);
        var hit=new EntityHitResult(target);((AlchemyProjectileState)potion).ironsNouveau$hit(hit);((AlchemyProjectileState)potion).ironsNouveau$hit(hit);
        h.assertTrue(target.hasEffect(net.minecraft.world.effect.MobEffects.MOVEMENT_SPEED),"Native positive potion status applied");
        h.assertTrue(hits.get()==1&&AbstractPotionFlaskItem.getStoredDoseCount(caster.getOffhandItem())==2,"Status success continues once; duplicate terminal hit neither repeats nor consumes a second dose");h.succeed();
    }

    @GameTest(template="empty") public static void phialArsOrbitHasOneMotionDriver(GameTestHelper h) {
        var caster=cow(h,5,5);var balance=new AtomicInteger(10000);
        var spell=new Spell(MethodSelf.INSTANCE,com.hollingsworth.arsnouveau.common.spell.effect.EffectOrbit.INSTANCE,part("compound_phial"));
        new SpellResolver(context(h,caster,spell,balance)).onCast(ItemStack.EMPTY,h.getLevel());
        var phials=h.getLevel().getEntitiesOfClass(CompoundPhialProjectileEntity.class,caster.getBoundingBox().inflate(8));h.assertTrue(!phials.isEmpty(),"Orbit creates native phial visuals");
        h.runAfterDelay(30,()->{
            for(var phial:phials){var state=(AlchemyProjectileState)phial;h.assertTrue(!phial.isRemoved()&&state.ironsNouveau$arsDriven()&&state.confluxTrajectory().position().distanceTo(phial.position())<.01,"Ars motion and native visual remain aligned");}
            h.succeed();
        });
    }
}
