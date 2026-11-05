package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import dev.ironsnouveau.compat.apprentice.EnderPlatform;
import jp.aquafactory.apprenticecodex.spell.arcanebeam.ArcaneBeamEntity;
import jp.aquafactory.apprenticecodex.spell.manaslash.ManaSlashProjectileEntity;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.item.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;

@GameTestHolder("irons_nouveau_apprentice_ender") @PrefixGameTestTemplate(false)
public final class ApprenticeEnderGameTests {
    @GameTest(template="empty") public static void registration(GameTestHelper h){
        for(var name:java.util.List.of("arcane_blast","arcane_beam","mana_slash","mana_slash_projectile","wavering_star")){
            var glyph=part(name);h.assertTrue(glyph!=null,"Registered "+name);
            h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Recipe "+name);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"AI hints "+name);
        }h.succeed();
    }
    @GameTest(template="empty") public static void blastSelectedTargetAndCharges(GameTestHelper h){
        var caster=cow(h,1,1);var target=cow(h,6,6);tough(target);caster.setYHeadRot(180);
        var mana=new AtomicInteger(10000);apply(h,caster,"arcane_blast",new EntityHitResult(target),mana);
        h.assertTrue(target.getHealth()<200&&EnderPlatform.charges(caster)==1,"Ars target overrides native eye ray and grants one charge");
        int paid=mana.get();apply(h,caster,"arcane_blast",new EntityHitResult(caster),mana);
        h.assertTrue(mana.get()==paid,"Self is not a hostile blast target");
        target.invulnerableTime=20;apply(h,caster,"arcane_blast",new EntityHitResult(target),mana);
        h.assertTrue(mana.get()==paid&&EnderPlatform.charges(caster)==1,"Failed damage does not consume mana or grant charge");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=60) public static void beamAllyAndEmptyMana(GameTestHelper h){
        var caster=cow(h,1,1);var actor=cow(h,4,4);ally(h,caster,actor);actor.setYRot(90);actor.setYHeadRot(-90);
        var mana=new AtomicInteger(10000);apply(h,caster,"arcane_beam",new EntityHitResult(actor),mana);
        var beams=h.getLevel().getEntitiesOfClass(ArcaneBeamEntity.class,actor.getBoundingBox().inflate(4));
        h.assertTrue(beams.size()==1,"Native beam spawned");var beam=beams.get(0);
        h.assertTrue(beam.getOwner()==caster&&beam.getLookAngle().x>.9,"Ally head determines direction while caster owns damage");
        int paid=mana.get();h.runAfterDelay(12,()->{h.assertTrue(mana.get()<paid,"Channel pays upkeep");mana.set(0);});
        h.runAfterDelay(23,()->{h.assertTrue(beam.isRemoved(),"Empty mana removes native beam");h.succeed();});
    }
    @GameTest(template="empty",timeoutTicks=60) public static void beamPosition(GameTestHelper h){
        var caster=cow(h,1,1);caster.setYHeadRot(-90);var origin=h.absoluteVec(new Vec3(4,4,4));
        apply(h,caster,"arcane_beam",new BlockHitResult(origin,Direction.UP,BlockPos.containing(origin),false),new AtomicInteger(10000));
        var beams=h.getLevel().getEntitiesOfClass(ArcaneBeamEntity.class,new AABB(origin,origin).inflate(1));
        h.assertTrue(beams.size()==1&&beams.get(0).position().distanceTo(origin)<.01,"Beam starts at selected position");
        var beam=beams.get(0);caster.discard();h.runAfterDelay(3,()->{h.assertTrue(beam.isRemoved(),"Owner loss ends position beam");h.succeed();});
    }
    @GameTest(template="empty",timeoutTicks=40) public static void slashSinglePayment(GameTestHelper h){
        var caster=cow(h,1,1);var actor=cow(h,4,4);ally(h,caster,actor);actor.setYHeadRot(-90);
        caster.setItemSlot(EquipmentSlot.MAINHAND,new ItemStack(Items.IRON_SWORD));var mana=new AtomicInteger(10000);
        apply(h,caster,"mana_slash",new EntityHitResult(actor),mana);
        var blades=h.getLevel().getEntitiesOfClass(ManaSlashProjectileEntity.class,actor.getBoundingBox().inflate(3));
        h.assertTrue(blades.size()==1&&blades.get(0).getOwner()==caster&&blades.get(0).getDeltaMovement().x>.9,"Native slash uses ally pose and caster ownership");
        int cost=io.redspace.ironsspellbooks.api.registry.SpellRegistry.getSpell(dev.ironsnouveau.platform.Locations.id("apprenticecodex:mana_slash")).getManaCost(1);
        h.assertTrue(mana.get()==10000-cost,"Exactly one startup payment");int paid=mana.get();
        h.runAfterDelay(22,()->{h.assertTrue(blades.get(0).isRemoved()&&mana.get()==paid,"Native lifetime without upkeep");h.succeed();});
    }
    @GameTest(template="empty") public static void mantleRequiresEquipment(GameTestHelper h){
        var player=HolyTestPlatform.player(h,new AtomicInteger());var mana=new AtomicInteger(10000);
        apply(h,player,"wavering_star",new EntityHitResult(player),mana);
        h.assertTrue(mana.get()==10000&&!jp.aquafactory.apprenticecodex.item.curios.shootingstarmantle.ShootingStarMantleRuntime.isHovering(player),"Missing mantle rejects without payment or free flight");h.succeed();
    }
}
