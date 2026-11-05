package dev.ironsnouveau.compat.apprentice;
import dev.arsconflux.api.context.CastContext;
import dev.arsconflux.api.damage.*;
import dev.arsconflux.api.school.*;
import dev.ironsnouveau.bridge.Resolution;
import jp.aquafactory.apprenticecodex.spell.frostrune.FrostRuneTrapBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
/** Block-entity persistent data retains the opt-in school snapshot across reloads. */
public final class FrostRunePower {
    private static final String KEY="irons_nouveau_frost_power";
    public static void bind(FrostRuneTrapBlockEntity trap,Resolution ctx){
        trap.getPersistentData().putString(KEY,SchoolDamage.current().toJson().toString());trap.setChanged();
    }
    public static void detonate(FrostRuneTrapBlockEntity trap,Runnable action){
        if(!trap.getPersistentData().contains(KEY)||!(trap.getLevel() instanceof ServerLevel world)
            ||trap.getOwnerUuid()==null||!(world.getEntity(trap.getOwnerUuid()) instanceof LivingEntity owner)){action.run();return;}
        SchoolWeights schools;
        try{schools=SchoolWeights.fromJson(com.google.gson.JsonParser.parseString(trap.getPersistentData().getString(KEY)).getAsJsonObject());}
        catch(RuntimeException bad){schools=SchoolWeights.EMPTY;}
        var weights=schools;var context=CastContext.detached(owner,null,null);
        SpellPower.during(context,weights,()->NativeSpellDamage.during(context,weights,()->{action.run();return null;}));
    }
    private FrostRunePower(){}
}
