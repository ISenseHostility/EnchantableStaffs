package isensehostility.enchantable_staffs.charge;

import isensehostility.enchantable_staffs.entity.AttackStrengthTracker;
import isensehostility.enchantable_staffs.entity.StaffHitTracker;
import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import isensehostility.enchantable_staffs.util.ModUtils;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BowlFoodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.SuspiciousStewItem;

/**
 * Charge gained from staff modifiers.
 */
public final class ModifierLogic {
    /** Envy only steals with (nearly) fully charged hits, like vanilla critical and sweep attacks. */
    public static final float ENVY_MIN_ATTACK_STRENGTH = 0.9F;
    /** Ticks before Envy can steal from the same creature again. */
    public static final int ENVY_COOLDOWN = 40;
    /** Charge Gluttony gets for each hunger point (half a drumstick) of food. */
    public static final int CHARGE_PER_HUNGER = 5;

    private ModifierLogic() {
    }

    /** Extra charge per tick from Cold/Heat Affinity staffs held in either hand. */
    public static int passiveBonus(Player player) {
        return passive(player, player.getMainHandItem()) + passive(player, player.getOffhandItem());
    }

    private static int passive(Player player, ItemStack stack) {
        if (!(stack.getItem() instanceof StaffItem)) {
            return 0;
        }
        StaffModifier modifier = StaffModifier.get(stack);
        if (modifier == StaffModifier.COLD_AFFINITY && ModUtils.isInTemperatureRange(player, -10.0F, 0.3F)) {
            return 1;
        }
        if (modifier == StaffModifier.HEAT_AFFINITY && ModUtils.isInTemperatureRange(player, 0.95F, 10.0F)) {
            return 1;
        }
        return 0;
    }

    /**
     * Left click with a Gluttony or Greed staff: feed it the off-hand item, or while sneaking,
     * as many as it takes to fill the charge up. Only ever looks at the sender's own items.
     */
    public static void onLeftClick(ServerPlayer player) {
        ItemStack staff = player.getMainHandItem();
        if (!(staff.getItem() instanceof StaffItem) || player.isSpectator() || ChargeManager.isFull(player)) {
            return;
        }
        ItemStack offhand = player.getOffhandItem();
        StaffModifier modifier = StaffModifier.get(staff);
        int perItem = feedValue(modifier, offhand);
        if (perItem <= 0) {
            return;
        }

        boolean creative = player.getAbilities().instabuild;
        int count = 1;
        if (player.isShiftKeyDown()) {
            int missing = ChargeManager.getMaxCharge(player) - ChargeManager.getCharge(player);
            count = (int) Math.min(Integer.MAX_VALUE, ((long) missing + perItem - 1) / perItem);
            if (!creative) {
                count = Math.min(count, offhand.getCount());
            }
        }

        ChargeManager.addCharge(player, (int) Math.min(Integer.MAX_VALUE, (long) perItem * count));
        if (!creative) {
            ItemStack remainder = modifier == StaffModifier.GLUTTONY ? foodRemainder(offhand) : ItemStack.EMPTY;
            offhand.shrink(count);
            giveRemainder(player, remainder, count);
        }
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                modifier == StaffModifier.GLUTTONY ? SoundEvents.GENERIC_EAT : SoundEvents.AMETHYST_BLOCK_CHIME,
                player.getSoundSource(), 0.6F, 1.2F);
        ChargeManager.sync(player, true);
    }

    /** What eating {@code food} leaves: the bowl of a stew, the bottle of honey. */
    private static ItemStack foodRemainder(ItemStack food) {
        if (food.getItem() instanceof BowlFoodItem || food.getItem() instanceof SuspiciousStewItem) {
            return new ItemStack(Items.BOWL);
        }
        Item remainder = food.getItem().getCraftingRemainingItem();
        return remainder != null ? new ItemStack(remainder) : ItemStack.EMPTY;
    }

    /** Gives the player {@code remainder} once for each of {@code count} foods: in the off-hand if that is empty now, else in the inventory. */
    private static void giveRemainder(ServerPlayer player, ItemStack remainder, int count) {
        int left = remainder.getCount() * count;
        while (left > 0) {
            ItemStack given = remainder.copyWithCount(Math.min(left, remainder.getMaxStackSize()));
            left -= given.getCount();
            if (player.getOffhandItem().isEmpty()) {
                player.setItemInHand(InteractionHand.OFF_HAND, given);
                continue;
            }
            player.getInventory().add(given);
            if (!given.isEmpty()) {
                player.drop(given, false);
            }
        }
    }

    /** Charge one of {@code stack} gives a staff with this modifier: food for Gluttony, ores and ingots for Greed. */
    public static int feedValue(StaffModifier modifier, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        if (modifier == StaffModifier.GLUTTONY) {
            FoodProperties food = stack.isEdible() ? stack.getItem().getFoodProperties() : null;
            return food != null ? food.getNutrition() * CHARGE_PER_HUNGER : 0;
        }
        if (modifier == StaffModifier.GREED) {
            return GreedValues.value(stack);
        }
        return 0;
    }

    /**
     * Envy: a fully charged melee hit with the staff steals charge equal to the target's max health,
     * once every {@link #ENVY_COOLDOWN} ticks per creature.
     */
    public static void onStaffHit(ServerPlayer attacker, LivingEntity target) {
        ItemStack staff = attacker.getMainHandItem();
        if (!(staff.getItem() instanceof StaffItem) || StaffModifier.get(staff) != StaffModifier.ENVY || ChargeManager.isFull(attacker)) {
            return;
        }
        if (((AttackStrengthTracker) attacker).enchantableStaffs$getAttackStrength() < ENVY_MIN_ATTACK_STRENGTH
                || !((StaffHitTracker) target).enchantableStaffs$tryEnvyDrain(ENVY_COOLDOWN)) {
            return;
        }
        ChargeManager.addCharge(attacker, (int) Math.ceil(target.getMaxHealth()));
        ChargeManager.sync(attacker, true);
    }
}
