package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.registry.ModComponents;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

/**
 * The temporary weapon enchantment applied by the Magical Strengthening spell
 * ({@code enchantable_staffs:magical_strengthening_weapon}, +1 + 1.5 damage per level).
 * It is in no enchanting, loot or trade tag, so it can't be found anywhere, and it is
 * stripped again when its timer runs out (see {@code ItemStackMixin}).
 */
public final class MagicalStrengthening {
    /** How long a weapon stays strengthened, in ticks. */
    public static final int DURATION = 600;

    private MagicalStrengthening() {
    }

    public static boolean isStrengthening(Holder<Enchantment> enchantment) {
        return enchantment.is(ModEnchantments.MAGICAL_STRENGTHENING_WEAPON);
    }

    public static boolean hasStrengthening(ItemStack stack) {
        if (!stack.isEnchanted()) {
            return false;
        }
        for (Holder<Enchantment> enchantment : stack.getEnchantments().keySet()) {
            if (isStrengthening(enchantment)) {
                return true;
            }
        }
        return false;
    }

    public static void apply(ItemStack weapon, Holder<Enchantment> strengthening, int level, long gameTime) {
        weapon.enchant(strengthening, level);
        weapon.set(ModComponents.strengthenedUntil(), gameTime + DURATION);
    }

    /**
     * Removes the enchantment (and its timer) once the stored game time has passed.
     * Strengthening without a timer (left over from older versions, where it could be
     * found as loot) is removed straight away.
     */
    public static void tickExpiry(ItemStack stack, Level level) {
        Long until = stack.get(ModComponents.strengthenedUntil());
        if (until != null) {
            if (level.getGameTime() < until) {
                return;
            }
            stack.remove(ModComponents.strengthenedUntil());
        } else if (!hasStrengthening(stack)) {
            return;
        }
        if (hasStrengthening(stack)) {
            EnchantmentHelper.updateEnchantments(stack, enchantments -> enchantments.removeIf(MagicalStrengthening::isStrengthening));
        }
    }
}
