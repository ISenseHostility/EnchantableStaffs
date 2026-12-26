package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.client.ClientHooks;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Carries one spell. Enchant it like a book, then combine it with a staff in an anvil, or use it to cast
 * the spell once: that takes no charge, but uses the scroll up.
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

    /** Whether the server lets players cast from scrolls. */
    public static boolean isCastable() {
        return ModConfig.get().staff.castFromScrolls;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        SpellEnchantment spell = SpellEnchantment.getSpell(stack);
        if (spell == null || !isCastable()) {
            return InteractionResultHolder.pass(stack);
        }
        SpellType type = spell.getType();
        if (level.isClientSide) {
            return type.isEnabled() ? InteractionResultHolder.success(stack) : InteractionResultHolder.pass(stack);
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (SpellCasting.handledWithoutCasting(serverPlayer, stack, type)) {
            return type.isEnabled() ? InteractionResultHolder.consume(stack) : InteractionResultHolder.fail(stack);
        }
        if (!SpellCasting.cast(serverPlayer, hand, stack, type, 0)) {
            return InteractionResultHolder.fail(stack);
        }
        if (!SpellCasting.isFree(player)) {
            stack.shrink(1);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (ClientHooks.isClient()) {
            ClientHooks.appendSpellTooltip(stack, tooltip, false);
        }
    }
}
