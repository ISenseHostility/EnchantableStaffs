package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.client.ClientHooks;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.spell.SpellFeedback;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class StaffItem extends Item implements SpellHolder {
    private final StaffTier tier;
    private final int enchantability;
    private final TagKey<Item> repairMaterials;

    public StaffItem(Properties properties, StaffTier tier, int enchantability, TagKey<Item> repairMaterials) {
        super(properties);
        this.tier = tier;
        this.enchantability = enchantability;
        this.repairMaterials = repairMaterials;
    }

    /** Max charge, regeneration and cost reduction this staff gives (see {@link StaffTier}). */
    public StaffTier getTier() {
        return tier;
    }

    @Override
    public boolean isValidRepairItem(ItemStack stack, ItemStack repairCandidate) {
        return repairCandidate.is(repairMaterials);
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
            boolean castable = type.isEnabled() && (SpellCasting.isSettingWarp(player, type) || SpellCasting.isFree(player)
                    || ClientHooks.getCharge() >= ClientHooks.getSpellCost(player, stack, type));
            return castable ? InteractionResultHolder.success(stack) : InteractionResultHolder.pass(stack);
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (SpellCasting.handledWithoutCasting(serverPlayer, stack, type)) {
            return type.isEnabled() ? InteractionResultHolder.consume(stack) : InteractionResultHolder.fail(stack);
        }

        int cost = SpellCasting.isFree(player) ? 0 : ChargeManager.getSpellCost(player, stack, type);
        int charge = ChargeManager.getCharge(player);
        if (charge < cost) {
            int max = ChargeManager.getMaxCharge(player);
            if (cost > max) {
                // Waiting won't help: say so, and how to raise the maximum.
                SpellFeedback.tell(serverPlayer, SpellFeedback.Reason.MAX_CHARGE_TOO_LOW, cost, max);
            } else {
                SpellFeedback.tell(serverPlayer, SpellFeedback.Reason.NOT_ENOUGH_CHARGE, charge, cost);
            }
            SpellFeedback.fizzle(serverPlayer);
            return InteractionResultHolder.fail(stack);
        }

        if (!SpellCasting.cast(serverPlayer, hand, stack, type, cost)) {
            return InteractionResultHolder.fail(stack);
        }
        if (cost > 0) {
            ChargeManager.tryConsume(serverPlayer, cost);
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
