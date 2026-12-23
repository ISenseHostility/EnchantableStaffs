package isensehostility.enchantable_staffs.mixin;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.CriterionTrigger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** {@code CriteriaTriggers.register} is private in vanilla 1.20.1 (Fabric API and Forge each open it their own way). */
@Mixin(CriteriaTriggers.class)
public interface CriteriaTriggersInvoker {
    @Invoker("register")
    static <T extends CriterionTrigger<?>> T enchantableStaffs$register(T trigger) {
        throw new AssertionError();
    }
}
