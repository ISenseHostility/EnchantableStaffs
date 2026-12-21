package isensehostility.enchantable_staffs.command;

import com.mojang.brigadier.CommandDispatcher;
import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.compat.Compat;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.permissions.PermissionCheck;
import net.minecraft.server.permissions.Permissions;

import java.util.Collection;

/**
 * {@code /staffs charge get [player]}, {@code /staffs charge set <players> <amount>} and
 * {@code /staffs charge add <players> <amount>}, for admins and map makers (permission level 2).
 * Charge always stays between 0 and the player's maximum.
 */
public final class StaffCommands {
    private StaffCommands() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("staffs")
                .requires(Commands.hasPermission(new PermissionCheck.Require(Permissions.COMMANDS_GAMEMASTER)))
                .then(Commands.literal("charge")
                        .then(Commands.literal("get")
                                .executes(context -> get(context.getSource(), context.getSource().getPlayerOrException()))
                                .then(Commands.argument("player", EntityArgument.player())
                                        .executes(context -> get(context.getSource(), EntityArgument.getPlayer(context, "player")))))
                        .then(Commands.literal("set")
                                .then(Commands.argument("players", EntityArgument.players())
                                        .then(Commands.argument("amount", Compat.integerArgument(0))
                                                .executes(context -> change(context.getSource(), EntityArgument.getPlayers(context, "players"),
                                                        Compat.getInteger(context, "amount"), false)))))
                        .then(Commands.literal("add")
                                .then(Commands.argument("players", EntityArgument.players())
                                        .then(Commands.argument("amount", Compat.integerArgument(Integer.MIN_VALUE))
                                                .executes(context -> change(context.getSource(), EntityArgument.getPlayers(context, "players"),
                                                        Compat.getInteger(context, "amount"), true)))))));
    }

    /** Tells the charge, and returns it (for {@code /execute store}). */
    private static int get(CommandSourceStack source, ServerPlayer player) {
        int charge = ChargeManager.getCharge(player);
        int max = ChargeManager.getMaxCharge(player);
        source.sendSuccess(() -> Component.translatable("commands.enchantable_staffs.charge.get", player.getDisplayName(), charge, max), false);
        return charge;
    }

    private static int change(CommandSourceStack source, Collection<ServerPlayer> players, int amount, boolean add) {
        for (ServerPlayer player : players) {
            long target = add ? (long) ChargeManager.getCharge(player) + amount : amount;
            ChargeManager.setCharge(player, (int) Math.max(0, Math.min(Integer.MAX_VALUE, target)));
            ChargeManager.sync(player, true);
        }
        String key = "commands.enchantable_staffs.charge." + (add ? "add" : "set");
        if (players.size() == 1) {
            ServerPlayer player = players.iterator().next();
            int charge = ChargeManager.getCharge(player);
            int max = ChargeManager.getMaxCharge(player);
            source.sendSuccess(() -> add
                    ? Component.translatable(key + ".single", amount, player.getDisplayName(), charge, max)
                    : Component.translatable(key + ".single", player.getDisplayName(), charge, max), true);
        } else {
            source.sendSuccess(() -> add
                    ? Component.translatable(key + ".multiple", amount, players.size())
                    : Component.translatable(key + ".multiple", players.size(), amount), true);
        }
        return players.size();
    }
}
