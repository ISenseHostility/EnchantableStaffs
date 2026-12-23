package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.advancement.CastSpellTrigger;
import isensehostility.enchantable_staffs.mixin.CriteriaTriggersInvoker;

public final class ModTriggers {
    private ModTriggers() {
    }

    public static void initialize() {
        CriteriaTriggersInvoker.enchantableStaffs$register(CastSpellTrigger.INSTANCE);
    }
}
