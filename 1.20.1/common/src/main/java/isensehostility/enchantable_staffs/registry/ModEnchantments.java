package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.spell.MagicalStrengtheningEnchantment;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.blay09.mods.balm.api.BalmRegistries;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.EnumMap;
import java.util.Map;

public final class ModEnchantments {
    public static final Map<SpellType, DeferredObject<Enchantment>> SPELLS = new EnumMap<>(SpellType.class);
    public static DeferredObject<Enchantment> MAGICAL_STRENGTHENING_WEAPON;

    private ModEnchantments() {
    }

    public static void initialize(BalmRegistries registries) {
        for (SpellType type : SpellType.values()) {
            SPELLS.put(type, registries.register(BuiltInRegistries.ENCHANTMENT, id -> new SpellEnchantment(type), EnchantableStaffs.id(type.getId())));
        }
        MAGICAL_STRENGTHENING_WEAPON = registries.register(BuiltInRegistries.ENCHANTMENT, id -> new MagicalStrengtheningEnchantment(),
                EnchantableStaffs.id("magical_strengthening_weapon"));
    }

    public static Enchantment get(SpellType type) {
        return SPELLS.get(type).get();
    }
}
