package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.client.ClientHooks;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellContext;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StaffItem extends Item implements SpellHolder {
    private final int enchantability;

    public StaffItem(Properties properties, int enchantability) {
        super(properties);
        this.enchantability = enchantability;
    }

    @Override
    public int getEnchantmentValue() {
        return enchantability;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        SpellEnchantment spell = SpellEnchantment.getSpell(stack);
        if (spell == null) {
            return InteractionResultHolder.pass(stack);
        }
        SpellType type = spell.getType();

        if (level.isClientSide) {
            // Prediction only, for the swing animation. The server decides.
            boolean castable = type.isEnabled() && ClientHooks.getCharge() >= ClientHooks.getSpellCost(player, type);
            return castable ? InteractionResultHolder.success(stack) : InteractionResultHolder.pass(stack);
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (!type.isEnabled()) {
            player.displayClientMessage(Component.translatable("message.enchantable_staffs.spell_disabled").withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        int cost = ChargeManager.getSpellCost(player, type);
        int charge = ChargeManager.getCharge(player);
        if (charge < cost) {
            player.displayClientMessage(Component.translatable("message.enchantable_staffs.not_enough_charge", charge, cost).withStyle(ChatFormatting.RED), true);
            return InteractionResultHolder.fail(stack);
        }

        int spellLevel = Math.max(1, EnchantmentHelper.getItemEnchantmentLevel(spell, stack));
        boolean success;
        try {
            success = type.getSpell().cast(new SpellContext((ServerLevel) level, serverPlayer, stack, hand, spellLevel));
        } catch (RuntimeException e) {
            EnchantableStaffs.LOGGER.error("Spell {} failed for {}", type.getId(), player.getScoreboardName(), e);
            success = false;
        }
        if (!success) {
            return InteractionResultHolder.fail(stack);
        }

        ChargeManager.tryConsume(serverPlayer, cost);
        player.awardStat(Stats.ITEM_USED.get(this));
        int cooldown = ModConfig.get().staff.cooldown;
        if (cooldown > 0) {
            for (DeferredObject<Item> staff : ModItems.STAFFS) {
                player.getCooldowns().addCooldown(staff.get(), cooldown);
            }
        }
        stack.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(hand));
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, level, tooltip, flag);
        if (ClientHooks.isClient()) {
            ClientHooks.appendSpellTooltip(stack, tooltip, true);
        }
    }

    /** Forge: don't replay the equip animation when only the staff's data changes. */
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    /** Fabric: same as above. */
    public boolean allowNbtUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }
}
