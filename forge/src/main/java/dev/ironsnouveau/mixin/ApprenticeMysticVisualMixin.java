package dev.ironsnouveau.mixin;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.ironsnouveau.compat.apprentice.HolyDefenses;
import jp.aquafactory.apprenticecodex.spell.mysticshield.MysticShieldShieldEntity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.minecraft.network.syncher.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.mysticshield.MysticShieldShieldEntity",remap=false)
public abstract class ApprenticeMysticVisualMixin {
    @Unique private static final EntityDataAccessor<Boolean> ironsNouveau$headFacing=SynchedEntityData.defineId(MysticShieldShieldEntity.class,EntityDataSerializers.BOOLEAN);
    @Inject(method="m_8097_",at=@At("RETURN"),remap=false)
    private void ironsNouveau$define(CallbackInfo ci) { ((MysticShieldShieldEntity)(Object)this).getEntityData().define(ironsNouveau$headFacing,false); }
    @Inject(method="setOwner",at=@At("RETURN"),remap=false)
    private void ironsNouveau$bind(LivingEntity owner,CallbackInfo ci) {
        if (HolyDefenses.current()!=null) ((MysticShieldShieldEntity)(Object)this).getEntityData().set(ironsNouveau$headFacing,true);
    }
    @ModifyExpressionValue(method="snapToOwner",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;m_20154_()Lnet/minecraft/world/phys/Vec3;"),remap=false)
    private Vec3 ironsNouveau$look(Vec3 original) {
        var self=(MysticShieldShieldEntity)(Object)this;
        return self.getEntityData().get(ironsNouveau$headFacing)&&self.getOwner()!=null?dev.arsconflux.api.execution.ExecutionAnchor.viewDirection(self.getOwner()):original;
    }
    @ModifyExpressionValue(method="snapToOwner",at=@At(value="INVOKE",target="Lnet/minecraft/world/entity/LivingEntity;m_146908_()F"),remap=false)
    private float ironsNouveau$yaw(float original) {
        var self=(MysticShieldShieldEntity)(Object)this;
        return self.getEntityData().get(ironsNouveau$headFacing)&&self.getOwner()!=null?self.getOwner().getYHeadRot():original;
    }
}
