package dev.ironsnouveau;
import static dev.ironsnouveau.ApprenticeBloodCases.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.compat.apprentice.HolyDefenseAdapter.Kind;
import dev.ironsnouveau.glyph.BridgeGlyph;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.events.CounterSpellEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.spell.forcefield.ForceFieldDefenseEvent;
import jp.aquafactory.apprenticecodex.spell.mysticshield.*;
import jp.aquafactory.apprenticecodex.spell.phalanxcharge.*;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.phys.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

public final class ApprenticeHolyDefenseCases {
    static void face(LivingEntity actor) { actor.setYRot(90); actor.setYHeadRot(-90); actor.setXRot(0); }
    static void apply(GameTestHelper h,LivingEntity caster,String id,HitResult hit,AtomicInteger mana) { ApprenticeFireCases.apply(h,caster,id,hit,mana); }
    static List<MysticShieldProjectileEntity> counters(GameTestHelper h,LivingEntity caster) { return h.getLevel().getEntitiesOfClass(MysticShieldProjectileEntity.class,caster.getBoundingBox().inflate(50)).stream().filter(e->e.getOwner()==caster).toList(); }
    public static void registration(GameTestHelper h) {
        for (var name:List.of("phalanx_charge","force_field","mystic_shield")) {
            var glyph=part(name); h.assertTrue(glyph instanceof BridgeGlyph && !((BridgeGlyph)glyph).nativeSelf(),"Manual defense "+name);
            h.assertTrue(glyph.getLocalizationKey().equals("spell.apprenticecodex."+name),"Official name key "+name);
            h.assertTrue(h.getLevel().getRecipeManager().byKey(glyph.getRegistryName()).isPresent(),"Scroll recipe "+name);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(glyph).isEmpty(),"Defense ability hints "+name);
        } h.succeed();
    }
    public static void forceAllyPayment(GameTestHelper h) {
        var caster=cow(h,1,1); var actor=cow(h,4,4); var enemy=cow(h,6,4); ApprenticeFireCases.ally(h,caster,actor);
        var mana=new AtomicInteger(10000); apply(h,caster,"force_field",new EntityHitResult(actor),mana); int startup=mana.get();
        h.assertTrue(HolyDefenses.get(actor,Kind.FIELD)!=null,"Ally owns local defense state");
        actor.hurt(h.getLevel().damageSources().mobAttack(enemy),6);
        h.assertTrue(actor.getHealth()==actor.getMaxHealth(),"Native incoming damage event protects ally");
        h.assertTrue(mana.get()<startup,"Interception charges the original account in addition to startup");
        apply(h,caster,"phalanx_charge",new EntityHitResult(actor),mana);
        h.assertTrue(actor.isBlocking(),"Parallel phalanx supplies its own virtual guard");
        HolyDefenses.get(actor,Kind.FIELD).cancel();
        h.assertTrue(actor.isBlocking()&&HolyDefenses.get(actor,Kind.PHALANX)!=null,"Ending a force field does not clear a parallel phalanx guard");
        h.succeed();
    }
    public static void forceProjectileExhaustion(GameTestHelper h) {
        var caster=cow(h,1,1); var actor=cow(h,5,5); var enemy=cow(h,8,5); ApprenticeFireCases.ally(h,caster,actor);
        var mana=new AtomicInteger(10000); apply(h,caster,"force_field",new EntityHitResult(actor),mana);
        var defense=HolyDefenses.get(actor,Kind.FIELD);
        var arrow=new Arrow(EntityType.ARROW,h.getLevel()); arrow.setOwner(enemy); arrow.setPos(actor.getEyePosition().add(1,0,0)); arrow.setDeltaMovement(-1,0,0); h.getLevel().addFreshEntity(arrow);
        int before=mana.get(); defense.scoped(()->{ForceFieldDefenseEvent.interceptNearbyProjectiles(h.getLevel(),1,actor,defense.data());return true;});
        h.assertTrue(arrow.isRemoved() || arrow.getDeltaMovement().x>0,"Native counter/deflection behavior retained");
        h.assertTrue(mana.get()<before,"Nearby interception pays an extra fee");
        mana.set(0); var second=new Arrow(EntityType.ARROW,h.getLevel()); second.setOwner(enemy); second.setPos(actor.getEyePosition().add(0,0,1)); second.setDeltaMovement(0,0,-1);h.getLevel().addFreshEntity(second);
        defense.scoped(()->{ForceFieldDefenseEvent.interceptNearbyProjectiles(h.getLevel(),1,actor,defense.data());return true;});
        h.assertTrue(HolyDefenses.get(actor,Kind.FIELD)==null,"Payment failure ends only the managed force field");h.succeed();
    }
    public static void mysticHeadAndCounter(GameTestHelper h) {
        var caster=cow(h,1,1); var actor=cow(h,5,5); var front=cow(h,8,5); var back=cow(h,2,5); ApprenticeFireCases.ally(h,caster,actor); face(actor);
        caster.setPos(caster.position().add(0,80,0)); actor.setPos(actor.position().add(0,80,0)); front.setPos(front.position().add(0,80,0));back.setPos(back.position().add(0,80,0));
        var mana=new AtomicInteger(10000); apply(h,caster,"mystic_shield",new EntityHitResult(actor),mana);
        var defense=HolyDefenses.get(actor,Kind.MYSTIC); h.assertTrue(defense!=null,"Ally shield active");
        actor.hurt(h.getLevel().damageSources().mobAttack(front),8);
        h.assertTrue(actor.getHealth()==actor.getMaxHealth(),"Shield follows head facing rather than opposite body yaw");
        actor.hurt(h.getLevel().damageSources().mobAttack(back),2);
        h.assertTrue(actor.getHealth()<actor.getMaxHealth(),"Rear attacks remain unblocked");
        defense.cancel();var list=counters(h,caster);
        h.assertTrue(!list.isEmpty()&&list.get(0).getDamageForGameTest()>0,"Stored native damage produces a real counterattack owned by payer");
        h.assertTrue(list.get(0).getDeltaMovement().x>0,"Counterattack uses actual ally head direction");
        h.assertTrue(HolyDefenses.get(actor,Kind.MYSTIC)==null,"Ended shield has no stale active state");h.succeed();
    }
    public static void mysticCounterspell(GameTestHelper h) {
        var caster=cow(h,1,1);var actor=cow(h,5,5);var enemy=cow(h,8,5);ApprenticeFireCases.ally(h,caster,actor);face(actor);
        var mana=new AtomicInteger(10000);apply(h,caster,"mystic_shield",new EntityHitResult(actor),mana);
        actor.hurt(h.getLevel().damageSources().mobAttack(enemy),8);
        MysticShieldDefenseEvent.onCounterSpell(new CounterSpellEvent(enemy,actor));
        h.assertTrue(HolyDefenses.get(actor,Kind.MYSTIC)==null,"Native counterspell terminates managed shield");
        h.assertTrue(counters(h,caster).isEmpty(),"Counterspell does not release stored damage");
        h.runAfterDelay(7,()->{h.assertTrue(h.getLevel().getEntitiesOfClass(MysticShieldShieldEntity.class,actor.getBoundingBox().inflate(5)).stream().noneMatch(e->e.getOwner()==actor),"Native shield fades and is removed");h.succeed();});
    }
    public static void rejection(GameTestHelper h) {
        var caster=cow(h,1,1);var enemy=cow(h,5,5);var mana=new AtomicInteger(10000);
        for(var id:List.of("phalanx_charge","force_field","mystic_shield")) {
            apply(h,caster,id,new EntityHitResult(enemy),mana);
            var p=h.absoluteVec(new Vec3(4,4,4));apply(h,caster,id,new BlockHitResult(p,net.minecraft.core.Direction.UP,net.minecraft.core.BlockPos.containing(p),false),mana);
        }
        h.assertTrue(mana.get()==10000,"Hostile executors and bare positions fail unpaid");
        apply(h,caster,"mystic_shield",new EntityHitResult(caster),mana);int after=mana.get();var original=HolyDefenses.get(caster,Kind.MYSTIC);
        apply(h,caster,"mystic_shield",new EntityHitResult(caster),mana);
        h.assertTrue(mana.get()==after&&HolyDefenses.get(caster,Kind.MYSTIC)==original,"Duplicate shield is rejected without clearing original accumulation");h.succeed();
    }
    public static void phalanxNpcThrust(GameTestHelper h) {
        var caster=cow(h,1,1);var actor=cow(h,5,5);var enemy=cow(h,9,5);ApprenticeFireCases.ally(h,caster,actor);face(actor);ApprenticeFireCases.tough(enemy);
        caster.setPos(caster.position().add(0,160,0));actor.setPos(actor.position().add(0,160,0));enemy.setPos(enemy.position().add(0,160,0));
        var mana=new AtomicInteger(10000);apply(h,caster,"phalanx_charge",new EntityHitResult(actor),mana);var defense=HolyDefenses.get(actor,Kind.PHALANX);h.assertTrue(defense!=null,"NPC phalanx starts");
        h.runAfterDelay(4,()->{
            h.assertTrue(actor.isBlocking(),"NPC uses native virtual shield and vanilla blocking");
            actor.hurt(h.getLevel().damageSources().mobAttack(enemy),6);h.assertTrue(actor.getHealth()==actor.getMaxHealth(),"NPC phalanx actually blocks frontal attacks");
            defense.cancel();
        });
        h.runAfterDelay(24,()->{
            h.assertTrue(enemy.getHealth()<200,"Native standby and thrust beam damage occurs after channel ends");
            h.assertTrue(!actor.isBlocking(),"Virtual NPC shield is cleared after thrust");
            h.assertTrue(h.getLevel().getEntitiesOfClass(PhalanxWeaponryEntity.class,actor.getBoundingBox().inflate(5)).stream().noneMatch(e->e.getOwner()==actor),"Native shield/spear finishes its animation lifetime");h.succeed();
        });
    }
    public static void nativeCastIsolation(GameTestHelper h) {
        var caster=cow(h,1,1);var player=HolyTestPlatform.player(h,new AtomicInteger());ApprenticeFireCases.ally(h,caster,player);h.getLevel().getScoreboard().addPlayerToTeam(player.getName().getString(),h.getLevel().getScoreboard().getPlayersTeam(caster.getStringUUID()));var enemy=cow(h,6,2);
        var global=MagicData.getPlayerMagicData(player);global.getSyncedData();var heal=SpellRegistry.getSpell(Locations.id("irons_spellbooks:heal"));global.initiateCast(heal,1,1000,CastSource.NONE,"");
        var mana=new AtomicInteger(10000);apply(h,caster,"force_field",new EntityHitResult(player),mana);
        var defense=HolyDefenses.get(player,Kind.FIELD);h.assertTrue(defense!=null,"Managed shield starts on allied player");player.hurt(h.getLevel().damageSources().mobAttack(enemy),6);h.assertTrue(global.isCasting()&&global.getCastingSpellId().equals(heal.getSpellId()),"Native unrelated cast remains intact while managed shield is active");
        defense.cancel();h.assertTrue(global.isCasting()&&global.getCastingSpellId().equals(heal.getSpellId()),"Managed completion does not reset unrelated native cast");global.resetCastingState();h.succeed();
    }
    public static void lostOwnerCleanup(GameTestHelper h) {
        var caster=cow(h,1,1);var actor=cow(h,5,5);var enemy=cow(h,8,5);ApprenticeFireCases.ally(h,caster,actor);face(actor);
        var mana=new AtomicInteger(10000);apply(h,caster,"mystic_shield",new EntityHitResult(actor),mana);apply(h,caster,"phalanx_charge",new EntityHitResult(actor),mana);actor.hurt(h.getLevel().damageSources().mobAttack(enemy),8);caster.discard();
        h.runAfterDelay(8,()->{h.assertTrue(HolyDefenses.get(actor,Kind.MYSTIC)==null,"Owner loss clears defense");h.assertTrue(counters(h,caster).isEmpty(),"Owner loss never turns stale stored damage into a counterattack");h.assertTrue(!actor.isBlocking()&&!HolyDefenses.occupied(actor,Kind.PHALANX),"Owner loss also removes virtual guard and retained spear state");h.succeed();});
    }
}
