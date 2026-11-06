package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.MethodTouch;
import dev.arsconflux.api.context.*;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.glyph.BridgeGlyph;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import jp.aquafactory.apprenticecodex.spell.moonlight.*;
import net.minecraft.core.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.*;
import net.minecraft.world.item.*;
import net.minecraft.world.item.enchantment.*;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;

@GameTestHolder("irons_nouveau_apprentice_moon_transcription") @PrefixGameTestTemplate(false)
public final class ApprenticeMoonTranscriptionGameTests {
    @GameTest(template="empty") public static void registrationsAndRealRecipes(GameTestHelper h) {
        for (var name : java.util.List.of("moon_light", "mana_transcription")) {
            h.assertTrue(part(name) instanceof BridgeGlyph && !((BridgeGlyph) part(name)).nativeSelf(), "Manual effect: " + name);
            h.assertTrue(h.getLevel().getRecipeManager().byKey(part(name).getRegistryName()).isPresent(), "Recipe: " + name);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(part(name)).isEmpty(), "AI hints: " + name);
        }
        h.succeed();
    }
    @GameTest(template="empty", timeoutTicks=35) public static void allyHeadQuickdrawAndCompleteCut(GameTestHelper h) {
        var caster=cow(h,1,1); var actor=cow(h,2,5); ally(h,caster,actor);
        actor.setYRot(90); actor.setYHeadRot(-90);
        var close=cow(h,3,5); var far=cow(h,8,5); var friend=cow(h,6,5);
        var board=h.getLevel().getScoreboard(); board.addPlayerToTeam(friend.getStringUUID(),board.getPlayersTeam(caster.getStringUUID()));
        tough(close); tough(far); tough(friend);
        close.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,200)); far.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED,200));
        var mana=new AtomicInteger(10000); apply(h,caster,"moon_light",new EntityHitResult(actor),mana);
        h.runAfterDelay(2,()-> {
            var blades=h.getLevel().getEntitiesOfClass(MoonLightKatanaEntity.class,actor.getBoundingBox().inflate(2));
            h.assertTrue(blades.size()==1&&blades.get(0).isTrailActive(),"Native quickdraw and trail enabled");
            h.assertTrue(blades.get(0).getOwner()==caster&&blades.get(0).getLookAngle().x>.99,"Ally head determines pose; payer retains owner");
            h.assertTrue(close.getHealth()<200&&!close.hasEffect(MobEffects.MOVEMENT_SPEED),"Native close slash and counterspell");
        });
        h.runAfterDelay(8,()-> {
            h.assertTrue(far.getHealth()<200&&!far.hasEffect(MobEffects.MOVEMENT_SPEED),"Native advancing cut and counterspell reach distant target");
            h.assertTrue(friend.getHealth()==200,"Friendly actor and intervening allies are protected");
            h.assertTrue(mana.get()==10000-SpellRegistry.getSpell(Locations.id("apprenticecodex:moon_light")).getManaCost(1),"Single native payment includes blade and cut");
        });
        h.runAfterDelay(23,()-> {
            h.assertTrue(h.getLevel().getEntitiesOfClass(MoonLightKatanaEntity.class,caster.getBoundingBox().inflate(20)).isEmpty()
                    &&h.getLevel().getEntitiesOfClass(MoonLightChargeCutEntity.class,caster.getBoundingBox().inflate(20)).isEmpty(),"Native payloads expire"); h.succeed();
        });
    }
    @GameTest(template="empty", timeoutTicks=20) public static void positionDirectionAndHostileFailure(GameTestHelper h) {
        var caster=cow(h,1,1); var enemy=cow(h,7,7); var mana=new AtomicInteger(10000);
        apply(h,caster,"moon_light",new EntityHitResult(enemy),mana);
        h.assertTrue(mana.get()==10000,"Hostile entity cannot execute a beneficial action");
        var glyph=(BridgeGlyph)part("moon_light"); var cast=context(h,caster,new Spell(MethodTouch.INSTANCE,glyph),mana);
        CastContexts.bind(cast,CastContext.of(cast,null,null).withIncomingDirection(new Vec3(0,0,1)));
        var pos=h.absolutePos(new BlockPos(5,3,3)); var point=pos.getCenter();
        glyph.onResolve(new BlockHitResult(point,Direction.UP,pos,false),h.getLevel(),caster,new SpellStats.Builder().build(),cast,new SpellResolver(cast));
        h.runAfterDelay(2,()-> {
            var cuts=h.getLevel().getEntitiesOfClass(MoonLightChargeCutEntity.class,new AABB(point,point).inflate(3));
            h.assertTrue(cuts.size()==1&&cuts.get(0).position().distanceTo(point)<.001&&cuts.get(0).getLookAngle().z>.99,"Selected position and incoming direction survive native callback");
            h.assertTrue(cuts.get(0).getOwner()==caster&&EffectResources.managed(cuts.get(0)),"Cut retains native ownership and prepaid lifecycle"); h.succeed();
        });
    }
    private static net.minecraft.server.level.ServerPlayer student(GameTestHelper h) {
        var p=ScrollProgressGameTests.player(h); p.giveExperiencePoints(10000); return p;
    }
    @GameTest(template="empty") public static void nativeEnchantmentPriorityAndCosts(GameTestHelper h) {
        var p=student(h); var sword=new ItemStack(Items.DIAMOND_SWORD);
        var enchantments=h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT);
        var sharp=enchantments.getOrThrow(Enchantments.SHARPNESS); var curse=enchantments.getOrThrow(Enchantments.VANISHING_CURSE);
        sword.enchant(sharp,3); sword.enchant(curse,1); sword.set(DataComponents.REPAIR_COST,3);
        p.setItemInHand(InteractionHand.MAIN_HAND,sword); p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.WRITABLE_BOOK));
        int xp=p.totalExperience; var mana=new AtomicInteger(10000); apply(h,p,"mana_transcription",new EntityHitResult(p),mana);
        h.assertTrue(EnchantmentHelper.getItemEnchantmentLevel(curse,p.getMainHandItem())==0
                &&EnchantmentHelper.getItemEnchantmentLevel(sharp,p.getMainHandItem())==3,"Native curse-first selection retained");
        h.assertTrue(p.getOffhandItem().is(Items.ENCHANTED_BOOK)&&EnchantmentHelper.getEnchantmentsForCrafting(p.getOffhandItem()).getLevel(curse)==1,"Real enchanted book created in physical offhand");
        h.assertTrue(p.getMainHandItem().getOrDefault(DataComponents.REPAIR_COST,0)==7&&p.totalExperience<xp&&mana.get()==9500,"Native anvil penalty, XP and one Mana cost"); h.succeed();
    }
    @GameTest(template="empty") public static void nativeResetMaterialAndCreativeRule(GameTestHelper h) {
        var p=student(h); var target=new ItemStack(Items.IRON_PICKAXE); target.set(DataComponents.REPAIR_COST,7);
        var catalyst=net.minecraft.core.registries.BuiltInRegistries.ITEM.get(Locations.id("apprenticecodex:spellstained_diamond"));
        p.setItemInHand(InteractionHand.MAIN_HAND,target); p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(catalyst,2));
        var mana=new AtomicInteger(10000); apply(h,p,"mana_transcription",new EntityHitResult(p),mana);
        h.assertTrue(target.getOrDefault(DataComponents.REPAIR_COST,0)==0&&p.getOffhandItem().getCount()==1&&mana.get()==9500,"Native reset consumes one real tagged material");
        p.setGameMode(net.minecraft.world.level.GameType.CREATIVE); target.set(DataComponents.REPAIR_COST,7);
        int xp=p.totalExperience; int count=p.getOffhandItem().getCount(); int paid=mana.get();
        apply(h,p,"mana_transcription",new EntityHitResult(p),mana);
        h.assertTrue(target.getOrDefault(DataComponents.REPAIR_COST,0)==0&&p.getOffhandItem().getCount()==count&&p.totalExperience==xp&&mana.get()==paid,"Native creative material/XP and Conflux creative Mana exemptions"); h.succeed();
    }
    @GameTest(template="empty") public static void invalidTranscriptionDoesNotConsume(GameTestHelper h) {
        var p=ScrollProgressGameTests.player(h); var sword=new ItemStack(Items.DIAMOND_SWORD);
        sword.enchant(h.getLevel().registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.SHARPNESS),3);
        p.setItemInHand(InteractionHand.MAIN_HAND,sword); p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(Items.WRITABLE_BOOK));
        var mana=new AtomicInteger(10000); var before=sword.copy(); apply(h,p,"mana_transcription",new EntityHitResult(p),mana);
        h.assertTrue(mana.get()==10000&&ItemStack.matches(before,sword)&&p.getOffhandItem().is(Items.WRITABLE_BOOK),"Insufficient XP leaves items and Mana unchanged");
        var npc=cow(h,3,3); apply(h,npc,"mana_transcription",new EntityHitResult(npc),mana);
        h.assertTrue(mana.get()==10000,"NPC recipient cannot lose Mana on a player-only operation"); h.succeed();
    }
}
