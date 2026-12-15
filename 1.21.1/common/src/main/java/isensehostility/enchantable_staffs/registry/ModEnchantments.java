package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Keys of the mod's data-driven enchantments. The spells themselves are keyed by
 * {@link isensehostility.enchantable_staffs.spell.SpellType#getKey()}.
 */
public final class ModEnchantments {
    /** Temporary weapon enchantment applied by the Magical Strengthening spell. Not obtainable otherwise. */
    public static final ResourceKey<Enchantment> MAGICAL_STRENGTHENING_WEAPON = key("magical_strengthening_weapon");

    private ModEnchantments() {
    }

    public static ResourceKey<Enchantment> key(String path) {
        return ResourceKey.create(Registries.ENCHANTMENT, EnchantableStaffs.id(path));
    }

    public static Holder<Enchantment> holder(HolderLookup.Provider registries, ResourceKey<Enchantment> key) {
        return registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
    }
}
