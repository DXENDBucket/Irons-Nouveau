package dev.ironsnouveau.mixin;
import dev.ironsnouveau.compat.apprentice.*;
import jp.aquafactory.apprenticecodex.entity.SummonWeaponEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
@Pseudo @Mixin(targets={
 "jp.aquafactory.apprenticecodex.spell.silentassassin.SilentAssassinRifleEntity",
 "jp.aquafactory.apprenticecodex.spell.lethalassault.LethalAssaultRifleEntity",
 "jp.aquafactory.apprenticecodex.spell.fujin.FujinKatanaEntity",
 "jp.aquafactory.apprenticecodex.spell.quickarms.QuickArmsHandgunEntity",
 "jp.aquafactory.apprenticecodex.spell.commencefire.CommenceFireRifleEntity",
 "jp.aquafactory.apprenticecodex.spell.breachingenemy.BreachingEnemyShotgunEntity",
 "jp.aquafactory.apprenticecodex.spell.bulletstream.BulletStreamMinigunEntity",
 "jp.aquafactory.apprenticecodex.spell.dualacrobat.DualAcrobatSmgEntity",
 "jp.aquafactory.apprenticecodex.spell.flyswatter.FlySwatterLauncherEntity"},remap=false)
public abstract class ApprenticeGunMixin implements NativeGunState {
 @Unique private GunBinding ironsNouveau$binding;
 public GunBinding ironsNouveau$gun(){return ironsNouveau$binding;}
 public void ironsNouveau$gun(GunBinding binding){ironsNouveau$binding=binding;}
 @Inject(method="getStandbyPosition",at=@At("HEAD"),cancellable=true,remap=false)
 private void ironsNouveau$standby(CallbackInfoReturnable<Vec3> cir){if(ironsNouveau$binding!=null)cir.setReturnValue(ironsNouveau$binding.standby());}
 @WrapMethod(method="tickOnServer",remap=false)
 private void ironsNouveau$tick(ServerLevel world,Operation<Void> original){
  var b=ironsNouveau$binding;if(b==null){original.call(world);return;}
  if(b.beforeTick())b.run(()->original.call(world));
 }
}
