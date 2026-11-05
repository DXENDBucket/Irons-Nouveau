package dev.ironsnouveau.mixin;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.gen.Invoker;
import net.minecraft.server.level.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import java.util.*;
@Pseudo @Mixin(targets="jp.aquafactory.apprenticecodex.spell.tamerspocket.TamersPocket",remap=false)
public interface ApprenticePocketAccess {
 @Invoker("isOwnedPetBy") static boolean ironsNouveau$owned(net.minecraft.world.entity.Entity pet,net.minecraft.world.entity.player.Player owner){throw new AssertionError();}
 @Invoker("findLookTarget") LivingEntity ironsNouveau$look(ServerPlayer player);
 @Invoker("findNearbyOwnedPets") List<LivingEntity> ironsNouveau$nearby(ServerLevel world,ServerPlayer player);
 @Invoker("findDeployPositions") List<BlockPos> ironsNouveau$positions(ServerPlayer player,int count);
 @Invoker("withdrawLockedPets") void ironsNouveau$withdraw(ServerPlayer player,List<UUID> ids);
 @Invoker("deployStoredPets") void ironsNouveau$deploy(ServerLevel world,ServerPlayer player,List<BlockPos> positions);
}
