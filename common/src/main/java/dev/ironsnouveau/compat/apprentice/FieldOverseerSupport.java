package dev.ironsnouveau.compat.apprentice;
import dev.ironsnouveau.casting.EffectResources;
import dev.arsconflux.api.resource.*;
import jp.aquafactory.apprenticecodex.spell.fieldoverseer.FieldOverseerStaffEntity;
public final class FieldOverseerSupport {
    private static final net.minecraft.resources.ResourceLocation ID=dev.ironsnouveau.platform.Locations.id("apprenticecodex:field_overseer");
    public static boolean managed(FieldOverseerStaffEntity staff){return EffectResources.managed(staff,ID);}
    public static int transfer(FieldOverseerStaffEntity staff){
        var account=EffectResources.account(staff);if(account==null)return 0;
        // This moves stored mana, rather than casting a spell: transfer units do not receive spell-cost discounts.
        ResourceAccount raw=new ResourceAccount(){
            public Object reservationKey(){return account.reservationKey();}public boolean free(){return account.free();}
            public boolean canSpend(int amount){return account.canSpend(amount);}public void spend(int amount){account.spend(amount);}
        };
        int request=Math.min(20,(int)Math.floor(staff.getMaxStaffMana()-staff.getCurrentMana()+1e-4));
        var unit=new ResourceCharge(raw,1);int amount=unit.affordableCount(Math.max(0,request));
        return amount>0&&new ResourceCharge(raw,amount).trigger(()->true)?amount:0;
    }
    private FieldOverseerSupport(){}
}
