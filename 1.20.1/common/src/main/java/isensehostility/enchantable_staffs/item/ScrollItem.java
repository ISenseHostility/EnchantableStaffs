package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.client.ClientHooks;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Carries one spell. Enchant it like a book, then combine it with a staff in an anvil.
 */
public class ScrollItem extends Item implements SpellHolder {
    public ScrollItem(Properties properties) {
        super(properties);
    }

    /** A scroll with this spell at its highest level. */
    public static ItemStack of(SpellType type) {
        ItemStack scroll = new ItemStack(ModItems.SCROLL.get());
        scroll.enchant(ModEnchantments.get(type), type.getMaxLevel());
        return scroll;
    }

    @Override
    public boolean isEnchantable(ItemStack stack) {
        return stack.getCount() == 1 && !stack.isEnchanted();
    }

    @Override
    public int getEnchantmentValue() {
        return 17;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (ClientHooks.isClient()) {
            ClientHooks.appendSpellTooltip(stack, tooltip, false);
        }
    }
}
