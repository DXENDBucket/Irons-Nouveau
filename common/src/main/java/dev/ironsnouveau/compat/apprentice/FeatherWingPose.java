package dev.ironsnouveau.compat.apprentice;
import dev.arsconflux.api.execution.ExecutionAnchor;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
public final class FeatherWingPose {
 public static void place(Entity wing,ExecutionAnchor anchor){var a=anchor.sample();var flat=new Vec3(a.direction().x,0,a.direction().z);if(flat.lengthSqr()<1e-8)flat=Vec3.directionFromRotation(0,anchor.entity()==null?wing.getYRot():anchor.entity().getYHeadRot());flat=flat.normalize();var pos=anchor.entity()==null?a.origin():a.origin().add(flat.scale(-.25)).add(0,-.4,0);ApprenticeAnchors.place(wing,pos,flat);}
 private FeatherWingPose(){}
}
