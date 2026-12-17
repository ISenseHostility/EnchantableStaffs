package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.client.ClientHooks;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellContext;
import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.TooltipDisplay;
import net.minecraft.world.level.Level;

import java.util.function.Consumer;

public class StaffItem extends Item implements SpellHolder {
    public StaffItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        SpellType type = SpellEnchantments.getSpell(stack);
        if (type == null) {
            return InteractionResult.PASS;
        }

        if (level.isClientSide()) {
            // Prediction only, for the swing animation. The server decides.
            boolean castable = type.isEnabled() && ClientHooks.getCharge() >= ClientHooks.getSpellCost(player, type);
            return castable ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (!type.isEnabled()) {
            serverPlayer.sendOverlayMessage(Component.translatable("message.enchantable_staffs.spell_disabled").withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }

        int cost = ChargeManager.getSpellCost(player, type);
        int charge = ChargeManager.getCharge(player);
        if (charge < cost) {
            serverPlayer.sendOverlayMessage(Component.translatable("message.enchantable_staffs.not_enough_charge", charge, cost).withStyle(ChatFormatting.RED));
            return InteractionResult.FAIL;
        }

        int spellLevel = Math.max(1, SpellEnchantments.getSpellLevel(stack));
        boolean success;
        try {
            success = type.getSpell().cast(new SpellContext((ServerLevel) level, serverPlayer, stack, hand, spellLevel));
        } catch (RuntimeException e) {
            EnchantableStaffs.LOGGER.error("Spell {} failed for {}", type.getId(), player.getScoreboardName(), e);
            success = false;
        }
        if (!success) {
            return InteractionResult.FAIL;
        }

        ChargeManager.tryConsume(serverPlayer, cost);
        player.awardStat(Stats.ITEM_USED.get(this));
        int cooldown = ModConfig.get().staff.cooldown;
        if (cooldown > 0) {
            // Every staff goes on cooldown, not just the one that was used.
            for (DeferredItem staff : ModItems.STAFFS) {
                player.getCooldowns().addCooldown(staff.asItem().getDefaultInstance(), cooldown);
            }
        }
        stack.hurtAndBreak(1, player, hand.asEquipmentSlot());
        return InteractionResult.CONSUME;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void appendHoverText(ItemStack stack, TooltipContext context, TooltipDisplay display, Consumer<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, display, tooltip, flag);
        if (ClientHooks.isClient()) {
            ClientHooks.appendSpellTooltip(stack, tooltip, true);
        }
    }

    /** Forge: don't replay the equip animation when only the staff's data changes. */
    public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
        return slotChanged || oldStack.getItem() != newStack.getItem();
    }

    /** Fabric: same as above. */
    public boolean allowComponentsUpdateAnimation(Player player, InteractionHand hand, ItemStack oldStack, ItemStack newStack) {
        return false;
    }
}
