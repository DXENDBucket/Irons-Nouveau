package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.glyph.BridgeGlyph;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import jp.aquafactory.apprenticecodex.spell.illuminatestellar.IlluminateStellarStarEntity;
import jp.aquafactory.apprenticecodex.spell.uniteluna.UniteLunaMoonEntity;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.*;
import net.minecraft.core.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
public final class ApprenticeCelestialCases {
    static LivingEntity high(GameTestHelper h,int x,int z){var e=cow(h,x,z);e.setPos(e.position().add(0,100,0));return e;}
    static void apply(GameTestHelper h,LivingEntity caster,String id,HitResult hit,AtomicInteger mana){ApprenticeFireCases.apply(h,caster,id,hit,mana);}
    static List<IlluminateStellarStarEntity> stars(GameTestHelper h,LivingEntity caster){return h.getLevel().getEntitiesOfClass(IlluminateStellarStarEntity.class,caster.getBoundingBox().inflate(150)).stream().filter(e->e.getOwner()==caster).toList();}
    static List<UniteLunaMoonEntity> moons(GameTestHelper h,LivingEntity caster){return h.getLevel().getEntitiesOfClass(UniteLunaMoonEntity.class,caster.getBoundingBox().inflate(150)).stream().filter(e->e.getOwner()==caster).toList();}
    public static void registration(GameTestHelper h){
        var resources=new HashMap<net.minecraft.resources.ResourceLocation,com.google.gson.JsonElement>();dev.ironsnouveau.compat.NativeGlyphResources.recipes(resources);
        for(var id:List.of("illuminate_stellar","unite_luna")){
            var glyph=part(id);h.assertTrue(glyph instanceof BridgeGlyph&&!((BridgeGlyph)glyph).nativeSelf(),"Manual celestial effect "+id);
            h.assertTrue(glyph.getLocalizationKey().equals("spell.apprenticecodex."+id),"Official name "+id);
            var json=resources.get(glyph.getRegistryName()).toString();h.assertTrue(json.contains(id+"_staff")&&!json.contains("spell_scroll"),"Real staff source instead of unobtainable scroll");
            h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Recipe loads "+id);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints "+id);
        }h.succeed();
    }
    public static void stellarAlly(GameTestHelper h){
        var caster=high(h,1,1);var actor=high(h,8,8);var target=high(h,20,8);ApprenticeFireCases.tough(target);ApprenticeFireCases.ally(h,caster,actor);
        actor.setYRot(90);actor.setYHeadRot(-90);caster.setYHeadRot(90);
        var mana=new AtomicInteger(10000);apply(h,caster,"illuminate_stellar",new EntityHitResult(actor),mana);var stars=stars(h,caster);
        h.assertTrue(stars.size()>=3&&stars.size()<=4,"Complete native star group");
        for(var star:stars){h.assertTrue(star.position().distanceTo(actor.getEyePosition())<1.5,"Ally is physical emitter");h.assertTrue(star.getDeltaMovement().x>0,"Fan follows ally head, not caster/body");}
        int paid=mana.get();h.assertTrue(paid<10000,"Startup paid");
        h.runAfterDelay(65,()->{h.assertTrue(target.getHealth()<200,"Native wait and fallback launch hit target");h.assertTrue(actor.getHealth()==actor.getMaxHealth(),"Ally emitter unharmed");h.assertTrue(mana.get()==paid,"Delayed stars do not charge a second activation");h.succeed();});
    }
    public static void moonPosition(GameTestHelper h){
        var caster=high(h,1,1);caster.setYHeadRot(-90);var origin=caster.getEyePosition().add(8,0,0);
        apply(h,caster,"unite_luna",new BlockHitResult(origin,Direction.UP,BlockPos.containing(origin),false),new AtomicInteger(10000));var moon=moons(h,caster).get(0);
        h.assertTrue(moon.position().distanceTo(origin)<1&&moon.getDeltaMovement().x>.49,"Position emits native moon in selected direction");
        h.runAfterDelay(17,()->{var tag=moon.saveWithoutId(new net.minecraft.nbt.CompoundTag());h.assertTrue(tag.getInt("Phase")==2&&moon.getDeltaMovement().x>0,"Native deceleration transitions to acceleration");});
        h.runAfterDelay(158,()->{h.assertTrue(moon.isRemoved(),"Native lifetime and fade complete");h.succeed();});
    }
    public static void moonCounter(GameTestHelper h){
        var caster=high(h,1,1);var actor=high(h,8,8);var target=high(h,10,8);ApprenticeFireCases.ally(h,caster,actor);ApprenticeFireCases.tough(target);actor.setYHeadRot(-90);
        var mana=new AtomicInteger(10000);apply(h,caster,"unite_luna",new EntityHitResult(actor),mana);var moon=moons(h,caster).get(0);
        float base=moon.saveWithoutId(new net.minecraft.nbt.CompoundTag()).getFloat("Damage");int paid=mana.get();moon.onAntiMagic(new MagicData());
        h.assertTrue(moon.getBurstKind()==2&&moon.getBurstCubeSize()==22,"Native antimagic burst size and synced visual state");
        h.assertTrue(Math.abs((200-target.getHealth())-3*base)<.1,"Native triple damage");
        h.assertTrue(actor.getHealth()==actor.getMaxHealth(),"Ally is protected from burst");h.assertTrue(mana.get()==paid,"Counterspell does not bill again");
        h.runAfterDelay(22,()->{h.assertTrue(moon.isRemoved(),"Burst visual lives through native fade then ends");h.succeed();});
    }
    public static void rejectionAndOwnerLoss(GameTestHelper h){
        var caster=high(h,1,1);var enemy=high(h,4,4);var mana=new AtomicInteger(10000);
        for(var id:List.of("illuminate_stellar","unite_luna"))apply(h,caster,id,new EntityHitResult(enemy),mana);
        h.assertTrue(mana.get()==10000,"Hostile executor rejected without payment");
        apply(h,caster,"illuminate_stellar",new EntityHitResult(caster),mana);apply(h,caster,"unite_luna",new EntityHitResult(caster),mana);
        var entities=new ArrayList<Entity>();entities.addAll(stars(h,caster));entities.addAll(moons(h,caster));caster.discard();
        h.runAfterDelay(2,()->{h.assertTrue(entities.stream().allMatch(Entity::isRemoved),"Owner loss clears delayed attacks without explosion");h.succeed();});
    }
    public static void stellarNoTarget(GameTestHelper h){
        var caster=high(h,1,1);caster.setPos(caster.position().add(0,70,0));var mana=new AtomicInteger(10000);
        apply(h,caster,"illuminate_stellar",new EntityHitResult(caster),mana);var stars=stars(h,caster);
        h.runAfterDelay(45,()->{h.assertTrue(stars.stream().allMatch(Entity::isRemoved),"No target produces native fade rather than an arbitrary straight shot");h.succeed();});
    }
}
