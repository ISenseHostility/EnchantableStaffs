package isensehostility.enchantable_staffs.spell;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Tells the caster why a spell did not go off: a red action bar message and a fizzle sound.
 * Spells give their reason with {@link #fail}; a spell that fails without one gets {@link Reason#FIZZLED}.
 */
public final class SpellFeedback {
    /** Holding use repeats a failed cast every 4 ticks: the fizzle sound plays at most this often. */
    private static final int FIZZLE_INTERVAL = 10;
    private static final Map<UUID, Long> LAST_FIZZLE = new ConcurrentHashMap<>();

    /** Whether the cast in progress has already told the caster why it failed. Spells only run on the server thread. */
    private static boolean explained;

    private SpellFeedback() {
    }

    /** Why a cast failed. Each one is the translation key {@code message.enchantable_staffs.<id>}. */
    public enum Reason {
        FIZZLED,
        SPELL_DISABLED,
        NOT_ENOUGH_CHARGE,
        MAX_CHARGE_TOO_LOW,
        NO_BLOCK,
        NO_AIM,
        NO_ROOM,
        PROTECTED,
        OCCUPIED,
        EVAPORATES,
        NO_ROOM_FOR_FIRE,
        NO_GROUND,
        UNDER_WATER,
        CANNOT_GROW,
        NOTHING_RIPE,
        FULL_HEALTH,
        NOBODY_HURT,
        NOBODY_TO_HEAL,
        NO_CURSES,
        NO_HARMFUL_EFFECTS,
        NO_CREATURES,
        NO_TARGET,
        NO_UNDEAD_THERE,
        NO_UNDEAD_NEARBY,
        ALREADY_ACTIVE,
        ALREADY_ACTIVE_FOREVER,
        NO_ELEMENTS,
        NO_WEAPON,
        ALREADY_STRENGTHENED,
        CHEST_BOUND,
        PEACEFUL,
        NO_WEATHER,
        ALREADY_CLEAR,
        WARP_UNSET,
        WARP_NOT_OWNER,
        WARP_OTHER_DIMENSION,
        WARP_OBSTRUCTED;

        public String getTranslationKey() {
            return "message.enchantable_staffs." + name().toLowerCase(Locale.ROOT);
        }
    }

    /** Tells the caster why the spell failed. Always returns {@code false}, for {@code return fail(...)}. */
    public static boolean fail(SpellContext context, Reason reason, Object... args) {
        tell(context.player(), reason, args);
        return false;
    }

    public static void tell(ServerPlayer player, Reason reason, Object... args) {
        explained = true;
        player.displayClientMessage(Component.translatable(reason.getTranslationKey(), args).withStyle(ChatFormatting.RED), true);
    }

    /** Call right before a spell runs. */
    public static void beginCast() {
        explained = false;
    }

    /** After a spell returned {@code false}: a generic message if it gave no reason, and the fizzle sound. */
    public static void castFailed(ServerPlayer player) {
        if (!explained) {
            tell(player, Reason.FIZZLED);
        }
        fizzle(player);
    }

    public static void fizzle(ServerPlayer player) {
        long now = player.level().getGameTime();
        Long last = LAST_FIZZLE.get(player.getUUID());
        if (last != null && now >= last && now - last < FIZZLE_INTERVAL) {
            return;
        }
        LAST_FIZZLE.put(player.getUUID(), now);
        player.level().playSound(null, player.getX(), player.getEyeY(), player.getZ(), SoundEvents.CANDLE_EXTINGUISH, SoundSource.PLAYERS, 1.0F, 1.0F);
    }

    public static void forget(Player player) {
        LAST_FIZZLE.remove(player.getUUID());
    }
}
