package isensehostility.enchantable_staffs.item;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.advancement.CastSpellTrigger;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.SpellContext;
import isensehostility.enchantable_staffs.spell.SpellEnchantment;
import isensehostility.enchantable_staffs.spell.SpellFeedback;
import isensehostility.enchantable_staffs.spell.SpellType;
import isensehostility.enchantable_staffs.spell.Spells;
import net.blay09.mods.balm.api.DeferredObject;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/**
 * What casting from a staff and from a scroll have in common. Paying for it is up to the item.
 */
final class SpellCasting {
    private SpellCasting() {
    }

    /** Using a Warp staff or scroll while sneaking sets its point instead of casting. */
    static boolean isSettingWarp(Player player, SpellType type) {
        return type == SpellType.WARP && player.isShiftKeyDown();
    }

    /** In creative mode spells cost nothing. */
    static boolean isFree(Player player) {
        return player.getAbilities().instabuild;
    }

    /**
     * What comes before paying: refuses a spell the server switched off, and sets the warp point, which is free.
     *
     * @return whether the use ends here
     */
    static boolean handledWithoutCasting(ServerPlayer player, ItemStack stack, SpellType type) {
        if (!type.isEnabled()) {
            SpellFeedback.tell(player, SpellFeedback.Reason.SPELL_DISABLED);
            SpellFeedback.fizzle(player);
            return true;
        }
        if (isSettingWarp(player, type)) {
            Spells.setWarpPoint(player, stack);
            return true;
        }
        return false;
    }

    /**
     * Casts the spell on {@code stack}. If it goes off, that counts for statistics and advancements, and every staff
     * and scroll goes on cooldown; if not, the player is told why.
     *
     * @param cost the charge the caller will take for it
     */
    static boolean cast(ServerPlayer player, InteractionHand hand, ItemStack stack, SpellType type, int cost) {
        SpellEnchantment spell = SpellEnchantment.getSpell(stack);
        int spellLevel = spell != null ? Math.max(1, EnchantmentHelper.getItemEnchantmentLevel(spell, stack)) : 1;
        boolean success;
        SpellFeedback.beginCast();
        try {
            success = type.getSpell().cast(new SpellContext(player.serverLevel(), player, stack, hand, spellLevel));
        } catch (RuntimeException e) {
            EnchantableStaffs.LOGGER.error("Spell {} failed for {}", type.getId(), player.getScoreboardName(), e);
            success = false;
        }
        if (!success) {
            SpellFeedback.castFailed(player);
            return false;
        }

        player.awardStat(Stats.ITEM_USED.get(stack.getItem()));
        if (spell != null) {
            CastSpellTrigger.INSTANCE.trigger(player, stack, spell, type, cost);
        }
        int cooldown = ModConfig.get().staff.cooldown;
        if (cooldown > 0) {
            for (DeferredObject<Item> staff : ModItems.STAFFS) {
                player.getCooldowns().addCooldown(staff.get(), cooldown);
            }
            player.getCooldowns().addCooldown(ModItems.SCROLL.get(), cooldown);
        }
        return true;
    }
}
