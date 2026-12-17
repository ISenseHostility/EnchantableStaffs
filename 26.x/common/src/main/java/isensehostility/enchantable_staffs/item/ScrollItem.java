package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.client.ClientHooks;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;

import java.util.function.Consumer;

/**
 * Carries one spell. Enchant it like a book, then combine it with a staff in an anvil.
 */
public class ScrollItem extends Item implements SpellHolder {
    /** Same as a book's enchantability... roughly. Set through Item.Properties#enchantable. */
    public static final int ENCHANTABILITY = 17;

    public ScrollItem(Properties properties) {
        super(properties);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (ClientHooks.isClient()) {
            ClientHooks.appendSpellTooltip(stack, tooltip, false);
        }
    }
}
