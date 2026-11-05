package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.*;
import dev.ironsnouveau.glyph.*;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class ApprenticeIceCases {
    private static void tough(LivingEntity e){e.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200);e.setHealth(200);}
    private static void apply(GameTestHelper h,LivingEntity caster,String id,HitResult target,AtomicInteger mana){
        var glyph=(BridgeGlyph)part(id);var ctx=context(h,caster,new Spell(MethodTouch.INSTANCE,glyph),mana);
        glyph.onResolve(target,h.getLevel(),caster,new SpellStats.Builder().build(),ctx,new SpellResolver(ctx));
    }
    private static BlockHitResult ground(GameTestHelper h){var p=h.absolutePos(new BlockPos(4,2,5));h.getLevel().setBlockAndUpdate(p,Blocks.STONE.defaultBlockState());return new BlockHitResult(p.getCenter().add(0,.5,0),Direction.UP,p,false);}
    public static void registration(GameTestHelper h){
        for(var id:List.of("frost_rune","inscribe_ice","lunar_aim","totem_of_permafrost","inscribe_ice_projectile","lunar_aim_projectile")){
            var glyph=part(id);h.assertTrue(glyph!=null,"Registered "+id);
            h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Scroll recipe "+id);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI tags "+id);
        }h.succeed();
    }
    public static void frost(GameTestHelper h){
        var caster=cow(h,1,1);var target=cow(h,5,5);tough(target);var mana=new AtomicInteger(10000);var hit=ground(h);
        apply(h,caster,"frost_rune",hit,mana);
        var tile=h.getLevel().getBlockEntity(hit.getBlockPos().above());
        h.assertTrue(tile instanceof jp.aquafactory.apprenticecodex.spell.frostrune.FrostRuneTrapBlockEntity,"Native trap placed");
        h.assertTrue(((jp.aquafactory.apprenticecodex.spell.frostrune.FrostRuneTrapBlockEntity)tile).getOwnerUuid().equals(caster.getUUID()),"Trap ownership");
        int paid=mana.get();apply(h,caster,"frost_rune",hit,mana);h.assertTrue(mana.get()==paid,"Occupied trap cannot charge again");
        h.runAfterDelay(90,()->{h.assertTrue(target.getHealth()<200,"Native armed trap detonates");h.assertTrue(h.getLevel().getBlockEntity(hit.getBlockPos().above())==null,"Native animation cleanup");h.succeed();});
    }
    public static void totem(GameTestHelper h){
        var caster=cow(h,1,1);var target=cow(h,6,5);tough(target);var mana=new AtomicInteger(10000);var hit=ground(h);
        apply(h,caster,"totem_of_permafrost",hit,mana);
        var list=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.totemofpermafrost.TotemOfPermafrostTotemEntity.class,new AABB(hit.getBlockPos()).inflate(3));
        h.assertTrue(list.size()==1,"Native totem placed");var totem=list.get(0);
        h.assertTrue(totem.getOwner()==caster&&EffectResources.managed(totem),"Totem owner and expiry lease");
        h.runAfterDelay(30,()->h.assertTrue(target.getHealth()<200&&target.getTicksFrozen()>0,"Native pulse damages and freezes"));
        h.runAfterDelay(130,()->{h.assertTrue(totem.isRemoved(),"Totem expires without native recast book");h.succeed();});
    }
    public static void fan(GameTestHelper h){
        var caster=cow(h,2,2);caster.setYRot(-90);caster.setYHeadRot(-90);var target=cow(h,6,2);tough(target);var mana=new AtomicInteger(10000);
        apply(h,caster,"inscribe_ice",new EntityHitResult(caster),mana);
        var daggers=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.inscribeice.InscribeIceDaggerEntity.class,caster.getBoundingBox().inflate(4));
        h.assertTrue(daggers.size()==3,"Level-one native full fan contains three daggers");
        h.assertTrue(daggers.stream().allMatch(e->e.getOwner()==caster&&EffectResources.managed(e)),"Fan children preserve source and lease");
        h.runAfterDelay(8,()->{h.assertTrue(target.getHealth()<200,"Fan has native damage");h.succeed();});
    }
    public static void lunar(GameTestHelper h){
        var caster=cow(h,2,2);var target=cow(h,2,2);target.setPos(target.position().add(0,6,0));tough(target);var mana=new AtomicInteger(10000);
        apply(h,caster,"lunar_aim",new EntityHitResult(target),mana);
        var arrows=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.lunaraim.LunarAimArrowEntity.class,caster.getBoundingBox().inflate(4));
        h.assertTrue(arrows.size()==4&&arrows.stream().allMatch(e->e.hasTarget()&&e.getOwner()==caster),"Four native homing arrows target selected enemy");
        h.runAfterDelay(70,()->{h.assertTrue(target.getHealth()<200,"Homing volley lands");h.succeed();});
    }
    public static void pricing(GameTestHelper h){
        var caster=cow(h,2,2);var form=(NativeFormAugment)part("lunar_aim_projectile");var spell=SpellRegistry.getSpell(form.spellId());
        var mana=new AtomicInteger(10000);var recipe=new Spell(MethodProjectile.INSTANCE,form);var ctx=context(h,caster,recipe,mana);
        int cost=(spell.getManaCost(1)+3)/4;
        h.assertTrue(form.initialCharge(ctx,List.of()).amount()==cost,"Quote is native cost divided by four");
        h.assertTrue(ChantTiming.occurrences(recipe,caster).get(0)==(spell.getEffectiveCastTime(1,caster)+3)/4,"Chant divided by four");
        h.assertTrue(RecastCooldowns.occurrences(List.of(recipe),caster).get(spell)==4,"Single-shot cooldown divided by four");
        h.assertTrue(RecastCooldowns.occurrences(List.of(new Spell(MethodSelf.INSTANCE,part("lunar_aim")),recipe),caster).get(spell)==1,"Full volley retains longest shared cooldown");
        var resolver=new SpellResolver(ctx);int upfront=resolver.getResolveCost();resolver.onCast(ItemStack.EMPTY,h.getLevel());
        h.assertTrue(mana.get()==10000-cost-upfront,"Actual shot cost: spent="+(10000-mana.get())+", native="+cost+", Ars="+upfront);h.succeed();
    }
    public static void dagger(GameTestHelper h){
        var caster=cow(h,2,2);caster.setYRot(-90);caster.setYHeadRot(-90);var target=cow(h,6,2);tough(target);
        var mana=new AtomicInteger(10000);var hits=new AtomicInteger();
        var probe=new AbstractEffect(Locations.id("irons_nouveau_test:ice_probe"),"Probe"){
            public void onResolve(HitResult hit,net.minecraft.world.level.Level world,LivingEntity owner,SpellStats stats,SpellContext ctx,SpellResolver resolver){if(hit instanceof EntityHitResult e&&e.getEntity()==target)hits.incrementAndGet();}
            public int getDefaultManaCost(){return 0;}public SpellTier defaultTier(){return SpellTier.ONE;}public boolean isEnabled(){return true;}
            protected Set<AbstractAugment> getCompatibleAugments(){return Set.of();}
        };
        var form=(NativeFormAugment)part("inscribe_ice_projectile");var nativeSpell=SpellRegistry.getSpell(form.spellId());
        h.assertTrue(form.adapter().manaCost(nativeSpell,1,caster)==(nativeSpell.getManaCost(1)+2)/3,"Dagger costs one third of level-one fan");
        var recipe=new Spell(MethodProjectile.INSTANCE,form,probe);
        new SpellResolver(context(h,caster,recipe,mana)).onCast(ItemStack.EMPTY,h.getLevel());
        h.runAfterDelay(10,()->{
            h.assertTrue(target.getHealth()<200&&hits.get()==1,"Native dagger damage resumes exactly one Ars effect");
            h.assertTrue(target.getActiveEffects().stream().anyMatch(e->e.getDescriptionId().contains("notched_frozen")),"Native frozen notch survives the replacement");
            h.succeed();
        });
    }
    public static void lunarOrbitBurst(GameTestHelper h){
        var caster=cow(h,4,4);var mana=new AtomicInteger(10000);var form=part("lunar_aim_projectile");
        new SpellResolver(context(h,caster,new Spell(MethodSelf.INSTANCE,com.hollingsworth.arsnouveau.common.spell.effect.EffectOrbit.INSTANCE,form),mana)).onCast(ItemStack.EMPTY,h.getLevel());
        var list=h.getLevel().getEntitiesOfClass(jp.aquafactory.apprenticecodex.spell.lunaraim.LunarAimArrowEntity.class,caster.getBoundingBox().inflate(8));
        h.assertTrue(!list.isEmpty(),"Orbit creates native moon arrow");var arrow=list.get(0);var state=(IceProjectileState)(Object)arrow;
        h.assertTrue(state.ironsNouveau$arsDriven(),"Orbit owns movement");
        h.runAfterDelay(5,()->{h.assertTrue(state.confluxTrajectory()!=null,"Carrier retained");state.ironsNouveau$hit(new BlockHitResult(arrow.position(),Direction.UP,arrow.blockPosition(),false));state.ironsNouveau$arsDriven(false);});
        h.runAfterDelay(9,()->h.assertTrue(arrow.isBursting()&&!arrow.isRemoved(),"Native burst visual persists beyond impact"));
        h.runAfterDelay(30,()->{h.assertTrue(arrow.isRemoved(),"Native burst cleans up");h.succeed();});
    }
}
