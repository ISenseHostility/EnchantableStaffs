package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.client.ClientHooks;
import isensehostility.enchantable_staffs.advancement.CastSpellTrigger;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellContext;
import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import isensehostility.enchantable_staffs.spell.SpellFeedback;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.Spells;
import net.blay09.mods.balm.world.item.DeferredItem;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;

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
        SpellType type = SpellEnchantments.getSpell(stack);
        if (type == null) {
            return InteractionResultHolder.pass(stack);
        }

        boolean settingWarp = type == SpellType.WARP && player.isShiftKeyDown();
        if (level.isClientSide) {
            // Prediction only, for the swing animation. The server decides.
            boolean castable = type.isEnabled() && (settingWarp || ClientHooks.getCharge() >= ClientHooks.getSpellCost(player, stack, type));
            return castable ? InteractionResultHolder.success(stack) : InteractionResultHolder.pass(stack);
        }

        ServerPlayer serverPlayer = (ServerPlayer) player;
        if (!type.isEnabled()) {
            SpellFeedback.tell(serverPlayer, SpellFeedback.Reason.SPELL_DISABLED);
            SpellFeedback.fizzle(serverPlayer);
            return InteractionResultHolder.fail(stack);
        }

        if (settingWarp) {
            // Saving the warp point is free: no charge, durability or cooldown.
            Spells.setWarpPoint(serverPlayer, stack);
            return InteractionResultHolder.consume(stack);
        }

        int cost = ChargeManager.getSpellCost(player, stack, type);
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

        int spellLevel = Math.max(1, SpellEnchantments.getSpellLevel(stack));
        boolean success;
        SpellFeedback.beginCast();
        try {
            success = type.getSpell().cast(new SpellContext((ServerLevel) level, serverPlayer, stack, hand, spellLevel));
        } catch (RuntimeException e) {
            EnchantableStaffs.LOGGER.error("Spell {} failed for {}", type.getId(), player.getScoreboardName(), e);
            success = false;
        }
        if (!success) {
            SpellFeedback.castFailed(serverPlayer);
            return InteractionResultHolder.fail(stack);
        }

        ChargeManager.tryConsume(serverPlayer, cost);
        player.awardStat(Stats.ITEM_USED.get(this));
        Holder<Enchantment> spell = SpellEnchantments.getSpellHolder(stack);
        if (spell != null) {
            CastSpellTrigger.INSTANCE.trigger(serverPlayer, stack, spell, type, cost);
        }
        int cooldown = ModConfig.get().staff.cooldown;
        if (cooldown > 0) {
            for (DeferredItem staff : ModItems.STAFFS) {
                player.getCooldowns().addCooldown(staff.asItem(), cooldown);
            }
        }
        stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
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
