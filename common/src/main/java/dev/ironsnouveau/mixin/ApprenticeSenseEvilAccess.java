package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import jp.aquafactory.apprenticecodex.network.packet.SenseEvilHighlightsPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import java.util.List;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.senseevil.SenseEvil",remap=false)
public interface ApprenticeSenseEvilAccess {
 @Invoker("getRange") double ironsNouveau$range(int level,LivingEntity caster);
 @Invoker("collectUndeadEntities") static void ironsNouveau$entities(ServerLevel world,LivingEntity viewer,AABB box,List<SenseEvilHighlightsPacket.TargetData> targets){throw new AssertionError();}
 @Invoker("collectUndeadSpawners") static void ironsNouveau$spawners(ServerLevel world,AABB box,List<SenseEvilHighlightsPacket.TargetData> targets){throw new AssertionError();}
}
