package dev.ironsnouveau;
import com.hollingsworth.arsnouveau.api.registry.GlyphRegistry;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.api.spell.wrapped_caster.LivingCaster;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.arsconflux.api.context.*;
import dev.arsconflux.api.resource.ResourceAccount;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.NativeSpellIndex;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.glyph.*;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class ApprenticeBloodCases {
    private static LivingEntity cow(GameTestHelper h,int x,int z){var e=h.spawn(EntityType.COW,x,3,z);e.setNoAi(true);e.setNoGravity(true);return e;}
    private static AbstractSpellPart part(String path){return GlyphRegistry.getSpellPart(NativeSpellIndex.glyphId(Locations.id("apprenticecodex",path)));}
    private static ResourceAccount account(AtomicInteger balance){return new ResourceAccount(){
        public Object reservationKey(){return balance;}public boolean canSpend(int n){return balance.get()>=n;}public void spend(int n){balance.addAndGet(-n);}};}
    private static SpellContext context(GameTestHelper h,LivingEntity caster,Spell spell,AtomicInteger balance){
        var source=new LivingCaster(caster){
            public boolean enoughMana(int amount){return balance.get()>=amount;}
            public void expendMana(int amount){balance.addAndGet(-amount);}
        };
        var ctx=new SpellContext(h.getLevel(),spell,caster,source,ItemStack.EMPTY);
        CastContexts.bind(ctx,CastContext.of(ctx,null,account(balance)));return ctx;
    }
    public static void mist(GameTestHelper h) {
        var caster=cow(h,1,1);var actor=cow(h,5,5);var enemy=cow(h,7,5);
        var board=h.getLevel().getScoreboard();var team=board.addPlayerTeam("mist"+caster.getId());
        board.addPlayerToTeam(caster.getStringUUID(),team);board.addPlayerToTeam(actor.getStringUUID(),team);
        var mana=new AtomicInteger(10000);var glyph=(BridgeGlyph)part("mist_form");
        var cast=context(h,caster,new Spell(MethodTouch.INSTANCE,glyph),mana);
        var stats=new SpellStats.Builder().build();var resolver=new SpellResolver(cast);
        glyph.onResolve(new EntityHitResult(enemy),h.getLevel(),caster,stats,cast,resolver);
        h.assertTrue(mana.get()==10000,"Hostile Mist target fails without spending");
        glyph.onResolve(new EntityHitResult(actor),h.getLevel(),caster,stats,cast,resolver);
        h.assertTrue(dev.ironsnouveau.compat.apprentice.MistActors.active(actor),"Native mist effect applies to ally");
        h.assertTrue(mana.get()<10000,"Successful mist spends mana");
        h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"Mist AI hints exist");
        actor.setOnGround(false);actor.setDeltaMovement(0,-1,0);actor.fallDistance=20;
        dev.ironsnouveau.compat.apprentice.MistActors.tick(actor);
        h.assertTrue(actor.getDeltaMovement().y>=-.081 && actor.fallDistance==0,"NPC mist falls slowly");
        var water=actor.blockPosition().above(3);h.getLevel().setBlockAndUpdate(water,net.minecraft.world.level.block.Blocks.WATER.defaultBlockState());
        actor.setPos(water.getX()+.5,water.getY()+1.02,water.getZ()+.5);
        actor.setDeltaMovement(0,-.1,0);
        dev.ironsnouveau.compat.apprentice.MistActors.tick(actor);
        h.assertTrue(actor.onGround() && actor.getDeltaMovement().y==0,"NPC mist stands on water");
        actor.setShiftKeyDown(true);
        h.assertTrue(!dev.ironsnouveau.compat.apprentice.MistActors.canStand(actor),"Sneaking permits sinking");
        actor.setShiftKeyDown(false);
        enemy.hurt(h.getLevel().damageSources().mobAttack(actor),1);
        h.assertTrue(!dev.ironsnouveau.compat.apprentice.MistActors.active(actor),"Native successful attack removes mist");
        h.succeed();
    }
    public static void registration(GameTestHelper h) {
        var glyph = part("bloody_arrow");
        h.assertTrue(glyph instanceof NativeFormAugment, "Blood arrow replaces projectile, not self fallback");
        h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(), "Native scroll recipe present");
        h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(), "Instinct tags present");
        h.succeed();
    }
    public static void higanbana(GameTestHelper h) {
        var caster=cow(h,1,1); var actor=cow(h,5,5); var target=cow(h,7,5);
        caster.setHealth(5); actor.setYRot(180); actor.setYHeadRot(-90);
        var board=h.getLevel().getScoreboard();var team=board.addPlayerTeam("higan"+caster.getId());
        board.addPlayerToTeam(caster.getStringUUID(),team);board.addPlayerToTeam(actor.getStringUUID(),team);
        var balance=new AtomicInteger(10000);
        var glyph=(BridgeGlyph)part("higanbana");
        var spell=new Spell(MethodTouch.INSTANCE,glyph);
        var cast=context(h,caster,spell,balance);
        glyph.onResolve(new EntityHitResult(target),h.getLevel(),caster,new SpellStats.Builder().build(),cast,new SpellResolver(cast));
        h.assertTrue(balance.get()==10000,"Hostile creature cannot execute beneficial slash and is not charged");
        glyph.onResolve(new EntityHitResult(actor),h.getLevel(),caster,new SpellStats.Builder().build(),cast,new SpellResolver(cast));
        var blades=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.higanbana.HiganbanaKatanaEntity.class,actor.getBoundingBox().inflate(3));
        h.assertTrue(blades.size()==1,"One native katana spawned at ally");
        var blade=blades.get(0);var position=blade.position();
        h.assertTrue(blade.getOwner()==caster,"Caster retains native ownership and life drain");
        h.assertTrue(position.x>actor.getX() && Math.abs(blade.getYRot()+90)<.1,"Ally head direction chooses sword pose, not body yaw");
        h.assertTrue(blade.getRemainingSlashCount()==4,"Native initial callback configures all four strikes");
        h.assertTrue(EffectResources.managed(blade),"Stationary weapon has lifecycle lease");
        actor.setPos(actor.position().add(0,0,4)); actor.setYHeadRot(90);
        h.runAfterDelay(8,()->{
            h.assertTrue(blade.position().distanceTo(position)<.01,"Native stationary slash does not follow moving ally");
            h.assertTrue(target.getHealth()<target.getMaxHealth(),"Native slash hits along chosen orientation");
            h.assertTrue(caster.getHealth()>5,"Native lifesteal heals caster");
        });
        h.runAfterDelay(40,()->{
            h.assertTrue(blade.isRemoved(),"Native sequence releases weapon after fourth slash");
            h.assertTrue(balance.get()<10000,"Successful summon is charged"); h.succeed();
        });
    }
    public static void brand(GameTestHelper h) {
        var caster=cow(h,2,2); var target=cow(h,7,2); var nearby=cow(h,7,4);
        caster.setHealth(5); caster.setYHeadRot(-90); caster.setYRot(-90);
        var balance=new AtomicInteger(10000);
        var glyph=part("blood_brand");
        h.assertTrue(glyph instanceof NativeFormAugment,"Brand uses native projectile replacement");
        h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"Brand AI hint exists");
        h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Brand scroll recipe exists");
        new SpellResolver(context(h,caster,new Spell(MethodProjectile.INSTANCE,glyph),balance)).onCast(ItemStack.EMPTY,h.getLevel());
        h.runAfterDelay(12,()->{
            h.assertTrue(target.getHealth()<target.getMaxHealth(),"Kunai direct damage landed");
            var state=ApprenticeBloodTestPlatform.brand(target);
            h.assertTrue(state!=null && state.casterUuid().equals(caster.getUUID()),"Native engraving belongs to original caster");
            var snapshot=(BloodBrandBinding.State)(Object)state;
            h.assertTrue(snapshot.ironsNouveau$snapshot()!=null,"Delayed burst preserves Conflux context");
            var restored=jp.aquafactory.apprenticecodex.spell.bloodbrand.BloodBrandState.load(state.save());
            h.assertTrue(((BloodBrandBinding.State)(Object)restored).ironsNouveau$snapshot()!=null,"Reload preserves managed brand marker");
            target.hurt(h.getLevel().damageSources().genericKill(),1000);
            h.assertTrue(nearby.getHealth()<nearby.getMaxHealth(),"Native death event bursts onto nearby enemy");
            h.assertTrue(caster.getHealth()>5,"Native blood burst heals original caster");
            h.assertTrue(balance.get()<10000,"Brand spends resources");
            h.succeed();
        });
    }
    public static void blade(GameTestHelper h){
        var caster=cow(h,2,2);var target=cow(h,7,2);caster.setYHeadRot(-90);caster.setYRot(-90);
        var hits=new AtomicInteger();var mana=new AtomicInteger(10000);
        var probe=new AbstractEffect(Locations.id("irons_nouveau_test:apprentice_blood_probe"),"Probe"){
            public void onResolve(HitResult hit,net.minecraft.world.level.Level world,LivingEntity owner,SpellStats stats,SpellContext ctx,SpellResolver resolver){if(hit instanceof EntityHitResult e&&e.getEntity()==target)hits.incrementAndGet();}
            public int getDefaultManaCost(){return 0;}public SpellTier defaultTier(){return SpellTier.ONE;}public boolean isEnabled(){return true;}
            protected java.util.Set<AbstractAugment> getCompatibleAugments(){return java.util.Set.of();}
        };
        var ctx=context(h,caster,new Spell(MethodProjectile.INSTANCE,part("bloody_arrow"),probe),mana);
        new SpellResolver(ctx).onCast(ItemStack.EMPTY,h.getLevel());
        h.runAfterDelay(12,()->{
            h.assertTrue(target.getHealth()<target.getMaxHealth(),"Native Bloody Arrow damages the target");
            h.assertTrue(hits.get()==1,"Successful native damage resumes remaining Ars effects exactly once");
            h.assertTrue(!h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.bloodyarrow.BloodyArrowOrbEntity.class,target.getBoundingBox().inflate(32)).isEmpty(),"Native healing orbs are created");
            h.assertTrue(mana.get()<10000,"Arrow creation is charged");h.succeed();
        });
    }
    public static void orbit(GameTestHelper h){
        var caster=cow(h,4,4);var mana=new AtomicInteger(10000);
        var spell=new Spell(MethodSelf.INSTANCE,com.hollingsworth.arsnouveau.common.spell.effect.EffectOrbit.INSTANCE,part("bloody_arrow"));
        var ctx=context(h,caster,spell,mana);new SpellResolver(ctx).onCast(ItemStack.EMPTY,h.getLevel());
        var blades=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.bloodyarrow.BloodyArrowEntity.class,caster.getBoundingBox().inflate(8));
        h.assertTrue(!blades.isEmpty(),"Orbit creates native Bloody Arrow visuals");
        h.assertTrue(blades.stream().allMatch(b->((BloodyArrowState)(Object)b).ironsNouveau$arsDriven()),"Ars owns orbit motion");
        h.runAfterDelay(60,()->{
            for(var blade:blades){
                h.assertTrue(!blade.isRemoved(),"Managed orbit remains active after 60 ticks");
                var state=(BloodyArrowState)(Object)blade;
                h.assertTrue(state.confluxTrajectory()!=null&&state.confluxTrajectory().position().distanceTo(blade.position())<.01,"One visual follows original Ars trajectory");
            }
            h.succeed();
        });
    }
}
