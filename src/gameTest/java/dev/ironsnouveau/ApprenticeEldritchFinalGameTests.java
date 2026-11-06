package dev.ironsnouveau;

import static dev.ironsnouveau.ApprenticeBloodCases.*;
import static dev.ironsnouveau.ApprenticeFireCases.*;
import com.hollingsworth.arsnouveau.api.spell.*;
import com.hollingsworth.arsnouveau.common.spell.method.MethodTouch;
import dev.arsconflux.api.context.*;
import dev.arsconflux.api.resource.ResourceAccount;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.*;
import dev.ironsnouveau.compat.apprentice.*;
import dev.ironsnouveau.glyph.BridgeGlyph;
import dev.ironsnouveau.platform.Locations;
import io.redspace.ironsspellbooks.api.events.SpellPreCastEvent;
import io.redspace.ironsspellbooks.api.magic.MagicData;
import io.redspace.ironsspellbooks.api.registry.SpellRegistry;
import io.redspace.ironsspellbooks.api.spells.CastSource;
import jp.aquafactory.apprenticecodex.compat.malum.MalumStaffChargeBridge;
import jp.aquafactory.apprenticecodex.config.ApprenticeCodexServerConfig;
import jp.aquafactory.apprenticecodex.item.pastelstaff.PastelStaff;
import jp.aquafactory.apprenticecodex.registry.EffectRegistry;
import jp.aquafactory.apprenticecodex.registry.ItemRegistry;
import jp.aquafactory.apprenticecodex.spell.paletteshift.PaletteShiftReceptionEvent;
import net.minecraft.core.*;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.*;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.*;
import net.neoforged.neoforge.gametest.*;
import java.util.concurrent.atomic.AtomicInteger;

@GameTestHolder("irons_nouveau_apprentice_eldritch_final") @PrefixGameTestTemplate(false)
public final class ApprenticeEldritchFinalGameTests {
    @GameTest(template="empty") public static void realEquipmentRecipesAndNativeGates(GameTestHelper h) {
        var recipes=new java.util.HashMap<net.minecraft.resources.ResourceLocation,com.google.gson.JsonElement>();
        dev.ironsnouveau.compat.NativeGlyphResources.recipes(recipes);
        for (var name:java.util.List.of("palette_shift","echo_cast","otherworld_lens","soul_conversion")) {
            h.assertTrue(part(name) instanceof BridgeGlyph&&!((BridgeGlyph)part(name)).nativeSelf(),"Manual adapter: "+name);
            h.assertTrue(!dev.arsconflux.api.glyph.GlyphAbilities.get(part(name)).isEmpty(),"Player-only utility hint: "+name);
            if (!name.equals("soul_conversion")||MalumStaffChargeBridge.isAvailable()) h.assertTrue(recipes.containsKey(part(name).getRegistryName()),"Real recipe: "+name);
        }
        h.assertTrue(recipes.get(part("palette_shift").getRegistryName()).toString().contains("pastel_staff"),"Equipment-only spell uses its obtainable staff");
        h.assertTrue(recipes.get(part("echo_cast").getRegistryName()).toString().contains("multicast_echo_staff"),"Echo uses its real staff");
        h.succeed();
    }
    @GameTest(template="empty") public static void nativePaletteReceptionAndBothHands(GameTestHelper h) {
        var p=ScrollProgressGameTests.player(h); var mana=new AtomicInteger(10000);
        apply(h,p,"palette_shift",new EntityHitResult(p),mana); h.assertTrue(mana.get()==10000,"Missing staff is free");
        p.setItemInHand(InteractionHand.MAIN_HAND,new ItemStack(ItemRegistry.PASTEL_STAFF.get()));
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(ItemRegistry.PASTEL_STAFF.get()));
        apply(h,p,"palette_shift",new EntityHitResult(p),mana);
        h.assertTrue(p.hasEffect(EffectRegistry.PALETTE_RECEPTION)&&mana.get()==9950,"Native reception status applied once");
        var fire=SpellRegistry.FIREBOLT_SPELL.get();
        var event=new SpellPreCastEvent(p,fire.getSpellId(),1,fire.getSchoolType(),CastSource.SPELLBOOK);
        PaletteShiftReceptionEvent.onSpellPreCast(event);
        h.assertTrue(event.isCanceled()&&!p.hasEffect(EffectRegistry.PALETTE_RECEPTION),"Native next-cast interception consumes reception");
        h.assertTrue(PastelStaff.readStoneAffinitySchool(p.getMainHandItem())==fire.getSchoolType()
                &&PastelStaff.readStoneAffinitySchool(p.getOffhandItem())==fire.getSchoolType(),"Native tint/affinity updated on both held staffs"); h.succeed();
    }
    @GameTest(template="empty") public static void echoNativeStackLimitAndInvalidRecipient(GameTestHelper h) {
        var p=ScrollProgressGameTests.player(h); var mana=new AtomicInteger(10000);
        apply(h,p,"echo_cast",new EntityHitResult(p),mana); h.assertTrue(mana.get()==10000,"Missing echo staff is free");
        p.setItemInHand(InteractionHand.OFF_HAND,new ItemStack(ItemRegistry.MULTICAST_ECHO_STAFF.get()));
        apply(h,p,"echo_cast",new EntityHitResult(p),mana);
        h.assertTrue(p.getEffect(EffectRegistry.ECHO_SPELL)!=null&&p.getEffect(EffectRegistry.ECHO_SPELL).getAmplifier()==0,"Native first echo charge");
        int limit=ApprenticeCodexServerConfig.multicastEchoStaffMaxMulticastCount()-1;
        p.addEffect(new MobEffectInstance(EffectRegistry.ECHO_SPELL,300,Math.max(0,limit))); int before=mana.get();
        apply(h,p,"echo_cast",new EntityHitResult(p),mana); h.assertTrue(mana.get()==before,"Native max charges do not spend Mana again");
        var mob=cow(h,4,4); apply(h,mob,"echo_cast",new EntityHitResult(mob),mana); h.assertTrue(mana.get()==before,"Non-player has no inert equipment buff");h.succeed();
    }
    @GameTest(template="empty") public static void soulConversionHasSafeOptionalMalumGate(GameTestHelper h) {
        var p=ScrollProgressGameTests.player(h); var mana=new AtomicInteger(10000);
        apply(h,p,"soul_conversion",new EntityHitResult(p),mana);
        h.assertTrue(mana.get()==10000,"Missing transducer/charge debt cannot consume Mana");
        if(!MalumStaffChargeBridge.isAvailable()) {
            h.assertTrue(!SpellRegistry.getSpell(Locations.id("apprenticecodex:soul_conversion")).isEnabled(),"Native spell disabled when Malum absent");
            h.assertTrue(h.getLevel().getRecipeManager().byKey(part("soul_conversion").getRegistryName()).isEmpty(),"No unusable Malum recipe");
        }
        h.succeed();
    }
    private static ServerPlayer viewer(GameTestHelper h) {
        var p=net.neoforged.neoforge.common.util.FakePlayerFactory.get(h.getLevel(),new com.mojang.authlib.GameProfile(java.util.UUID.randomUUID(),"LensStudent"));
        p.setPos(h.absoluteVec(new Vec3(1.5,2,1.5))); return p;
    }
    private static BlockHitResult surface(GameTestHelper h,ServerPlayer p,int x) {
        var pos=h.absolutePos(new BlockPos(x,3,1)); h.getLevel().setBlockAndUpdate(pos,Blocks.STONE.defaultBlockState());
        return new BlockHitResult(new Vec3(pos.getX(),p.getEyeY(),pos.getZ()+.5),Direction.WEST,pos,false);
    }
    private static CastSession lens(GameTestHelper h,ServerPlayer p,BlockHitResult target,AtomicInteger mana,int ticks) {
        var glyph=(BridgeGlyph)part("otherworld_lens"); var spell=SpellRegistry.getSpell(Locations.id("apprenticecodex:otherworld_lens"));
        var account=new ResourceAccount(){public Object reservationKey(){return mana;}public boolean canSpend(int n){return mana.get()>=n;}public void spend(int n){mana.addAndGet(-n);}};
        var frame=CastContext.detached(p,target,account).withExecutor(p);
        var ctx=new Resolution(h.getLevel(),frame,spell,glyph.definition(),new SpellStats.Builder().build());
        var driver=new LensExecution(ctx,p,target,ticks); h.assertTrue(driver.prepare(),"Native target safety accepts selected surface");
        var session=new CastSession(h.getLevel(),frame,new CastPlan(glyph.getRegistryName(),spell.getSpellResource(),1,0,new CastModifiers(0,1),ticks),
                AimSource.fixed(new CastAim(p.getEyePosition(),new Vec3(1,0,0),null)),driver,hit->{}).billing(new TriggerMana(p,null,account),true);
        h.assertTrue(new TriggerMana(p,null,account).triggerAmount(spell.getManaCost(1),()->CastSessions.start(session)),"Native session placed and paid"); return session;
    }
    @GameTest(template="empty",timeoutTicks=35) public static void lensNativeLifetimeAndContinuousPayments(GameTestHelper h) {
        var p=viewer(h); var target=surface(h,p,4); var place=target.getBlockPos().relative(target.getDirection()); var mana=new AtomicInteger(10000);
        var session=lens(h,p,target,mana,22);
        h.assertTrue(!h.getLevel().getBlockState(place).isAir(),"Native lens block/session established");
        h.runAfterDelay(24,()-> {
            h.assertTrue(!session.active()&&h.getLevel().getBlockState(place).isAir(),"Natural expiry closes native window");
            h.assertTrue(mana.get()==10000-3*SpellRegistry.getSpell(Locations.id("apprenticecodex:otherworld_lens")).getManaCost(1),"Startup plus two native ten-tick pulses"); h.succeed();
        });
    }
    @GameTest(template="empty",timeoutTicks=25) public static void lensManaFailureClosesWithoutTouchingIronCast(GameTestHelper h) {
        var p=viewer(h); var target=surface(h,p,4); var place=target.getBlockPos().relative(target.getDirection());
        var nativeData=MagicData.getPlayerMagicData(p); nativeData.initiateCast(SpellRegistry.FIREBOLT_SPELL.get(),1,100,CastSource.SPELLBOOK,"");
        var mana=new AtomicInteger(35); var session=lens(h,p,target,mana,100);
        h.runAfterDelay(13,()-> {
            h.assertTrue(!session.active()&&mana.get()==0&&h.getLevel().getBlockState(place).isAir(),"Insufficient pulse Mana closes and cleans window");
            h.assertTrue(nativeData.isCasting()&&nativeData.getCastingSpellId().equals(SpellRegistry.FIREBOLT_SPELL.get().getSpellId()),"Private lens completion preserves other native cast state");
            nativeData.resetCastingState();h.succeed();
        });
    }
    @GameTest(template="empty") public static void replacedLensSessionCannotRemoveNewWindow(GameTestHelper h) {
        var p=viewer(h); var a=surface(h,p,4); var balance=new AtomicInteger(10000); var first=lens(h,p,a,balance,100);
        var bPos=h.absolutePos(new BlockPos(6,3,4));h.getLevel().setBlockAndUpdate(bPos,Blocks.STONE.defaultBlockState());
        var b=new BlockHitResult(new Vec3(bPos.getX(),p.getEyeY(),bPos.getZ()+.5),Direction.WEST,bPos,false);
        var second=lens(h,p,b,balance,100); var place=b.getBlockPos().relative(b.getDirection());
        first.finish(CastSession.EndReason.DENIED);
        h.assertTrue(!h.getLevel().getBlockState(place).isAir(),"Old expected-session completion cannot delete replacement");
        h.getLevel().setBlockAndUpdate(place,Blocks.GOLD_BLOCK.defaultBlockState()); second.finish(CastSession.EndReason.DENIED);
        h.assertTrue(h.getLevel().getBlockState(place).is(Blocks.GOLD_BLOCK),"Cleanup preserves a replacement block");h.succeed();
    }
    @GameTest(template="empty") public static void lensRejectsDistantObstructedAndNonSolidTargets(GameTestHelper h) {
        var p=viewer(h); var balance=new AtomicInteger(10000); var far=surface(h,p,12);
        apply(h,p,"otherworld_lens",far,balance);h.assertTrue(balance.get()==10000,"Out-of-range Ars hit rejected");
        var near=surface(h,p,5); h.getLevel().setBlockAndUpdate(h.absolutePos(new BlockPos(3,3,1)),Blocks.STONE.defaultBlockState());
        apply(h,p,"otherworld_lens",near,balance); h.assertTrue(balance.get()==10000,"Occluded target rejected");
        h.getLevel().setBlockAndUpdate(h.absolutePos(new BlockPos(3,3,1)),Blocks.AIR.defaultBlockState());
        h.getLevel().setBlockAndUpdate(near.getBlockPos(),Blocks.GLASS.defaultBlockState());
        apply(h,p,"otherworld_lens",near,balance);h.assertTrue(balance.get()==10000,"Native solid opaque surface condition retained");h.succeed();
    }
}
