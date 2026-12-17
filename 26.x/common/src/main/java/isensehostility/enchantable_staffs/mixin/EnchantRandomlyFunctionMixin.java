package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.loot.functions.EnchantRandomlyFunction;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

/**
 * Spells switched off in the config are left out of {@code enchant_randomly}
 * loot (chest books, trial chamber vaults and so on).
 */
@Mixin(EnchantRandomlyFunction.class)
public abstract class EnchantRandomlyFunctionMixin {
    @ModifyArg(method = "run", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/util/Util;getRandomSafe(Ljava/util/List;Lnet/minecraft/util/RandomSource;)Ljava/util/Optional;"))
    private List<Holder<Enchantment>> enchantableStaffs$dropDisabledSpells(List<Holder<Enchantment>> candidates) {
        if (candidates.stream().noneMatch(SpellEnchantments::isDisabledSpell)) {
            return candidates;
        }
        return candidates.stream().filter(enchantment -> !SpellEnchantments.isDisabledSpell(enchantment)).toList();
    }
}
