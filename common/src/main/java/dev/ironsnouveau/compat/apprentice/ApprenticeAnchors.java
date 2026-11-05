package dev.ironsnouveau.compat.apprentice;
import dev.arsconflux.api.execution.ExecutionAnchor;
import dev.ironsnouveau.bridge.Resolution;
import net.minecraft.world.phys.*;
import net.minecraft.world.entity.Entity;
public final class ApprenticeAnchors {
 public static ExecutionAnchor beneficial(Resolution ctx,HitResult hit){
  var a=ExecutionAnchor.beneficial(ctx.withTarget(hit).context(),ExecutionAnchor.Basis.EYES,Vec3.ZERO);
  return a!=null&&a.valid(ctx.world(),ctx.context())?a:null;
 }
 public static void place(Entity entity,Vec3 pos,Vec3 direction){
  entity.setPos(pos);entity.setYRot((float)Math.toDegrees(Math.atan2(-direction.x,direction.z)));
  entity.setXRot((float)-Math.toDegrees(Math.atan2(direction.y,direction.horizontalDistance())));entity.hasImpulse=true;
 }
 private ApprenticeAnchors(){}
}
