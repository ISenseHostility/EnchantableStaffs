package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.client.ClientHooks;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

/**
 * Carries one spell. Enchant it like a book, then combine it with a staff in an anvil, or use it to cast
 * the spell once: that takes no charge, but uses the scroll up.
 */
public class ScrollItem extends Item implements SpellHolder {
    /** Same as a book's enchantability... roughly. Set through Item.Properties#enchantable. */
    public static final int ENCHANTABILITY = 17;

    public ScrollItem(Properties properties) {
        super(properties);
    }

    /** Whether the server lets players cast from scrolls. */
    public static boolean isCastable() {
        return ModConfig.get().staff.castFromScrolls;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        SpellType type = SpellEnchantments.getSpell(stack);
        if (type == null || !isCastable()) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide()) {
            return type.isEnabled() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (SpellCasting.handledWithoutCasting(serverPlayer, stack, type)) {
            return type.isEnabled() ? InteractionResult.CONSUME : InteractionResult.FAIL;
        }
        if (!SpellCasting.cast(serverPlayer, hand, stack, type, 0)) {
            return InteractionResult.FAIL;
        }
        if (!SpellCasting.isFree(player)) {
            stack.shrink(1);
        }
        return InteractionResult.CONSUME;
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
