package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import jp.aquafactory.apprenticecodex.spell.tirovolley.TiroVolley;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tirovolley.TiroVolley",remap=false)
public interface ApprenticeTiroAccess {
 @Invoker("spawnDueMuskets") void ironsNouveau$spawn(ServerLevel world,int level,LivingEntity caster,TiroVolley.TiroVolleyCastData data);
}
