package dev.ironsnouveau.compat.apprentice;
import dev.arsconflux.api.execution.ExecutionAnchor;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.Vec3;
public final class EvocationBladePose {
    public static void place(Entity weapon,ExecutionAnchor anchor,boolean precision){
        var pose=anchor.sample();var flat=new Vec3(pose.direction().x,0,pose.direction().z);
        if(flat.lengthSqr()<1e-8)flat=Vec3.directionFromRotation(0,anchor.entity()==null?weapon.getYRot():anchor.entity().getYHeadRot());
        flat=flat.normalize();var base=anchor.entity()==null?pose.origin():pose.origin().add(0,-.75,0);
        ApprenticeAnchors.place(weapon,base,flat);
        if(!precision&&anchor.entity()!=null)weapon.move(MoverType.SELF,flat.scale(.5));
    }
    private EvocationBladePose(){}
}
