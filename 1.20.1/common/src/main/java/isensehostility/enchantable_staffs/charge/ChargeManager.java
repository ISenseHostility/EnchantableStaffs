package isensehostility.enchantable_staffs.charge;

import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.network.ChargeSyncMessage;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.blay09.mods.balm.api.Balm;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Server-authoritative charge state, stored in the player's persistent data.
 * <p>
 * The maximum is derived every tick from config + active effects instead of
 * being stored, so it can never get stuck after milk, death or a config change.
 * The owning player (and only that player) receives updates.
 */
public final class ChargeManager {
    private static final String ROOT = "enchantable_staffs";
    private static final String CHARGE = "charge";
    private static final String ESCALATION = "escalation_level";
    private static final String EFFICIENT_ELEMENT = "efficient_element";
    /** Hundredths of a charge point earned by regeneration bonuses but not paid out yet. */
    private static final String REGEN_PROGRESS = "regen_progress";

    private static final Map<UUID, int[]> LAST_SENT = new ConcurrentHashMap<>();

    private ChargeManager() {
    }

    public static CompoundTag data(Player player) {
        CompoundTag persistent = Balm.getHooks().getPersistentData(player);
        if (!persistent.contains(ROOT, Tag.TAG_COMPOUND)) {
            persistent.put(ROOT, new CompoundTag());
        }
        return persistent.getCompound(ROOT);
    }

    public static int getCharge(Player player) {
        return data(player).getInt(CHARGE);
    }

    public static void setCharge(Player player, int charge) {
        data(player).putInt(CHARGE, Math.max(0, Math.min(charge, getMaxCharge(player))));
    }

    public static void addCharge(Player player, int amount) {
        setCharge(player, getCharge(player) + amount);
    }

    public static boolean isFull(Player player) {
        return getCharge(player) >= getMaxCharge(player);
    }

    /**
     * Base maximum plus the best staff bonus in the inventory (tier and Capacity), scaled by
     * Charge Breakdown (takes priority) or Charge Escalation.
     */
    public static int getMaxCharge(Player player) {
        int base = Math.max(1, ModConfig.get().maxCharge) + StaffStats.maxChargeBonus(player);
        MobEffectInstance breakdown = player.getEffect(ModEffects.CHARGE_BREAKDOWN.get());
        if (breakdown != null) {
            return Math.max(1, (int) (base * 1.5D / (breakdown.getAmplifier() + 2)));
        }
        MobEffectInstance escalation = player.getEffect(ModEffects.CHARGE_ESCALATION.get());
        if (escalation != null) {
            return base * (escalation.getAmplifier() + 2);
        }
        return base;
    }

    public static Element getEfficientElement(Player player) {
        CompoundTag data = data(player);
        return data.contains(EFFICIENT_ELEMENT) ? Element.byId(data.getInt(EFFICIENT_ELEMENT)) : null;
    }

    public static void setEfficientElement(Player player, Element element) {
        data(player).putInt(EFFICIENT_ELEMENT, element.getId());
    }

    /**
     * Charge a spell costs this player when cast with {@code staff}: the staff's tier and Thrift
     * take their share off first, then Elemental Efficiency takes 15% off per level, but only for
     * spells of the chosen element.
     */
    public static int getSpellCost(Player player, ItemStack staff, SpellType type, Element efficientElement) {
        int cost = StaffStats.reduceCost(type.getBaseChargeCost(), staff);
        MobEffectInstance efficiency = player.getEffect(ModEffects.ELEMENTAL_EFFICIENCY.get());
        if (efficiency != null && efficientElement != null && type.hasElement(efficientElement)) {
            cost = Math.max(0, cost * (100 - efficiencyPercent(efficiency)) / 100);
        }
        return cost;
    }

    /** How much cheaper Elemental Efficiency makes spells of its element: 15% per level. */
    public static int efficiencyPercent(MobEffectInstance efficiency) {
        return Math.min(100, 15 * (efficiency.getAmplifier() + 1));
    }

    public static int getSpellCost(Player player, ItemStack staff, SpellType type) {
        return getSpellCost(player, staff, type, getEfficientElement(player));
    }

    public static boolean tryConsume(ServerPlayer player, int cost) {
        int charge = getCharge(player);
        if (charge < cost) {
            return false;
        }
        setCharge(player, charge - cost);
        sync(player, true);
        return true;
    }

    /** Runs at the start of every server player tick. */
    public static void tick(ServerPlayer player) {
        CompoundTag data = data(player);

        // Escalation always ends in Breakdown, whether it expired or was cleared (milk, commands...).
        MobEffectInstance escalation = player.getEffect(ModEffects.CHARGE_ESCALATION.get());
        if (escalation != null) {
            data.putInt(ESCALATION, escalation.getAmplifier() + 1);
        } else if (data.getInt(ESCALATION) > 0) {
            int amplifier = data.getInt(ESCALATION) - 1;
            data.remove(ESCALATION);
            player.addEffect(new MobEffectInstance(ModEffects.CHARGE_BREAKDOWN.get(), 1200, amplifier));
        }

        int max = getMaxCharge(player);
        int charge = data.getInt(CHARGE);
        if (charge < max) {
            int regen = Math.max(0, ModConfig.get().chargeRegenPerTick) + ModifierLogic.passiveBonus(player);
            // Staff bonuses are percentages of the normal rate: keep the fraction for the next tick.
            int progress = data.getInt(REGEN_PROGRESS) + regen * StaffStats.regenerationBonus(player);
            regen += progress / 100;
            data.putInt(REGEN_PROGRESS, progress % 100);
            charge = Math.min(max, charge + regen);
        } else if (charge > max) {
            charge = max;
        }
        data.putInt(CHARGE, charge);

        sync(player, false);
    }

    /** Charge is lost on death, and a pending Escalation -> Breakdown transition is dropped. */
    public static void onDeath(ServerPlayer player) {
        CompoundTag data = data(player);
        data.putInt(CHARGE, 0);
        data.remove(ESCALATION);
    }

    public static void sync(ServerPlayer player, boolean force) {
        if (Balm.getHooks().isFakePlayer(player)) {
            return; // machines of other mods have no client, and sending to them can crash
        }
        int charge = getCharge(player);
        int max = getMaxCharge(player);
        Element element = getEfficientElement(player);
        int elementId = element != null ? element.getId() : -1;

        int[] last = LAST_SENT.get(player.getUUID());
        boolean changed = last == null || last[0] != charge || last[1] != max || last[2] != elementId;
        if (!changed) {
            return;
        }
        // Plain regeneration is throttled; anything else goes out right away.
        boolean important = force || last == null || last[1] != max || last[2] != elementId || charge >= max || charge < last[0];
        if (!important && player.tickCount % 4 != 0) {
            return;
        }
        LAST_SENT.put(player.getUUID(), new int[]{charge, max, elementId});
        Balm.getNetworking().sendTo(player, new ChargeSyncMessage(charge, max, elementId));
    }

    public static void forget(Player player) {
        LAST_SENT.remove(player.getUUID());
    }
}
