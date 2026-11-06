package dev.ironsnouveau.compat.apprentice;

import dev.ironsnouveau.api.LocationSpellAdapter;
import dev.ironsnouveau.bridge.Resolution;
import dev.ironsnouveau.casting.EffectResources;
import dev.ironsnouveau.mixin.ApprenticeExtractAccess;
import dev.arsconflux.api.damage.NativeSpellDamage;
import jp.aquafactory.apprenticecodex.registry.EntityRegistry;
import jp.aquafactory.apprenticecodex.spell.extract.ExtractPotionProjectileEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.*;

/** A selected location receives the complete native splash/lingering payload, paid with a held flask dose. */
public final class ExtractAdapter implements LocationSpellAdapter {
    public boolean applyAt(Resolution raw,HitResult hit) {
        if(hit.getType()==HitResult.Type.MISS)return false;
        var ctx=raw.withTarget(hit);var pos=BlockPos.containing(hit.getLocation());
        if(!ctx.world().hasChunksAt(pos.offset(-4,0,-4),pos.offset(4,0,4))||ctx.world().isOutsideBuildHeight(pos)||!ctx.world().getWorldBorder().isWithinBounds(pos))return false;
        var dose=FlaskDose.prepare(ctx.caster(),((ApprenticeExtractAccess)ctx.spell()).ironsNouveau$amplifier(ctx.level(),ctx.caster()));
        if(dose==null)return false;
        var potion=new ExtractPotionProjectileEntity(EntityRegistry.EXTRACT_POTION_PROJECTILE.get(),ctx.world(),ctx.damageOwner());
        potion.setItem(dose.potion());potion.setPos(hit.getLocation());
        ((AlchemyProjectileState)potion).ironsNouveau$alchemy(new AlchemyBinding(ctx.context(),true,null));NativeSpellDamage.bind(potion,ctx.context());
        if(!EffectResources.spawnOnce(ctx,potion,2))return false;
        if(!dose.commit()){potion.discard();return false;}
        ((AlchemyProjectileState)potion).ironsNouveau$hit(hit);
        return true;
    }
}
