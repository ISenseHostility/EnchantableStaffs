package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.advancement.CastSpellTrigger;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.minecraft.core.registries.Registries;

/**
 * Advancement triggers. {@code enchantable_staffs:cast_spell} fires after every spell that went off,
 * so data packs can add their own spell advancements.
 */
public final class ModTriggers {
    private ModTriggers() {
    }

    public static void initialize(BalmRegistrars registrars) {
        registrars.registrar(Registries.TRIGGER_TYPE, triggers -> triggers.register("cast_spell", id -> CastSpellTrigger.INSTANCE));
    }
}
