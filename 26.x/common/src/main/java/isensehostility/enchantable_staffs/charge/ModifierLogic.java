package isensehostility.enchantable_staffs.charge;

import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.config.StaffConfig;
import isensehostility.enchantable_staffs.entity.AttackStrengthTracker;
import isensehostility.enchantable_staffs.entity.StaffHitTracker;
import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import isensehostility.enchantable_staffs.util.ModUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Charge gained from staff modifiers.
 */
public final class ModifierLogic {
    /** Envy only steals with (nearly) fully charged hits, like vanilla critical and sweep attacks. */
    public static final float ENVY_MIN_ATTACK_STRENGTH = 0.9F;
    /** Ticks before Envy can steal from the same creature again. */
    public static final int ENVY_COOLDOWN = 40;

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
     * Left click with a Gluttony or Greed staff: feed it the off-hand item.
     * Only ever looks at the sender's own items.
     */
    public static void onLeftClick(ServerPlayer player) {
        ItemStack staff = player.getMainHandItem();
        if (!(staff.getItem() instanceof StaffItem) || player.isSpectator() || ChargeManager.isFull(player)) {
            return;
        }
        ItemStack offhand = player.getOffhandItem();
        if (offhand.isEmpty()) {
            return;
        }

        int gained = 0;
        StaffModifier modifier = StaffModifier.get(staff);
        FoodProperties food = offhand.get(DataComponents.FOOD);
        if (modifier == StaffModifier.GLUTTONY && food != null) {
            int nutrition = food.nutrition();
            gained = (int) Math.ceil(nutrition / 4.0D);
        } else if (modifier == StaffModifier.GREED) {
            gained = greedValue(offhand.getItem());
        }

        if (gained > 0) {
            ChargeManager.addCharge(player, gained);
            if (!player.getAbilities().instabuild) {
                offhand.shrink(1);
            }
            player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                    modifier == StaffModifier.GLUTTONY ? SoundEvents.GENERIC_EAT.value() : SoundEvents.AMETHYST_BLOCK_CHIME,
                    player.getSoundSource(), 0.6F, 1.2F);
            ChargeManager.sync(player, true);
        }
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

    public static int greedValue(Item item) {
        StaffConfig.Greed greed = ModConfig.get().greed;
        if (item == Items.COAL || item == Items.CHARCOAL) return greed.coal;
        if (item == Items.RAW_COPPER || item == Items.COPPER_INGOT) return greed.copper;
        if (item == Items.RAW_IRON || item == Items.IRON_INGOT) return greed.iron;
        if (item == Items.REDSTONE) return greed.redstone;
        if (item == Items.LAPIS_LAZULI) return greed.lapis;
        if (item == Items.RAW_GOLD || item == Items.GOLD_INGOT) return greed.gold;
        if (item == Items.EMERALD) return greed.emerald;
        if (item == Items.AMETHYST_SHARD) return greed.amethyst;
        if (item == Items.QUARTZ) return greed.quartz;
        if (item == Items.DIAMOND) return greed.diamond;
        if (item == Items.NETHERITE_SCRAP) return greed.netheriteScrap;
        if (item == Items.NETHERITE_INGOT) return greed.netherite;
        return 0;
    }
}
