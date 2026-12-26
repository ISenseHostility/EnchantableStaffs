package isensehostility.enchantable_staffs.e2e;

import isensehostility.enchantable_staffs.client.ClientHooks;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.client.BalmClient;
import net.blay09.mods.balm.api.event.TickPhase;
import net.blay09.mods.balm.api.event.TickType;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Client half of the end-to-end session; joins a dedicated server running {@link E2EDriver}. */
public final class E2EClientDriver {
    private final List<String> results = new ArrayList<>();
    private int ticks;
    private int chargeBeforeCast;
    private int breadBeforeAttack;
    private boolean failed;

    private E2EClientDriver() {
    }

    public static void init() {
        if (!E2EDriver.ENABLED) {
            return;
        }
        // Balm only wires up client tick events once its client runtime exists.
        BalmClient.getRuntime();
        E2EClientDriver driver = new E2EClientDriver();
        Balm.getEvents().onTickEvent(TickType.Client, TickPhase.End, driver::tick);
    }

    private void tick(Minecraft mc) {
        if (mc.player == null || mc.level == null) {
            return;
        }
        ticks++;
        switch (ticks) {
            case 100 -> mc.player.getInventory().selected = 0; // the server remembers the slot of the last session
            case 120 -> {
                check(ClientHooks.getMaxCharge() > 0, "charge synced on join (" + ClientHooks.getCharge() + "/" + ClientHooks.getMaxCharge() + ")");
                check(SpellType.HEAL.getBaseChargeCost() == Integer.getInteger("enchantable_staffs.e2e.healCost", 50),
                        "server config synced (heal cost " + SpellType.HEAL.getBaseChargeCost() + ")");
                screenshot(mc, "e2e-1-hud");
                chargeBeforeCast = ClientHooks.getCharge();
            }
            case 125 -> mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            case 145 -> {
                check(ClientHooks.getCharge() < chargeBeforeCast, "casting Heal spent charge (" + chargeBeforeCast + " -> " + ClientHooks.getCharge() + ")");
                check(mc.player.getHealth() > 8.0F, "Heal healed the player (" + mc.player.getHealth() + ")");
                check(mc.player.getCooldowns().isOnCooldown(mc.player.getMainHandItem().getItem()), "staff cooldown reached the client");
                screenshot(mc, "e2e-2-after-cast");
                breadBeforeAttack = mc.player.getOffhandItem().getCount();
                mc.player.setXRot(-90.0F); // look at the sky so the attack doesn't hit a block
            }
            case 150 -> KeyMapping.click(mc.options.keyAttack.getDefaultKey());
            case 170 -> check(mc.player.getOffhandItem().getCount() == breadBeforeAttack - 1,
                    "Gluttony ate one bread on left click (" + breadBeforeAttack + " -> " + mc.player.getOffhandItem().getCount() + ")");
            case 175 -> {
                mc.player.setXRot(20.0F);
                mc.setScreen(new InventoryScreen(mc.player));
            }
            case 180 -> {
                // Hover the Fireball staff and hold Shift for the detailed tooltip (needs xdotool on the X display).
                double scale = mc.getWindow().getGuiScale();
                int left = (mc.getWindow().getGuiScaledWidth() - 176) / 2;
                int top = (mc.getWindow().getGuiScaledHeight() - 166) / 2;
                xdotool("search --name Minecraft windowfocus --sync %1 mousemove --window %1 "
                        + (int) ((left + 8 + 18 + 8) * scale) + " " + (int) ((top + 142 + 8) * scale) + " keydown shift");
            }
            case 188 -> check(net.minecraft.client.gui.screens.Screen.hasShiftDown(), "shift held for the tooltip");
            case 190 -> screenshot(mc, "e2e-3-tooltip");
            case 195 -> {
                xdotool("keyup shift");
                mc.setScreen(null);
                mc.player.getInventory().selected = 2;
            }
            case 260 -> { // full charge again, and the cooldown is over
                chargeBeforeCast = ClientHooks.getCharge();
                mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            }
            case 280 -> {
                check(mc.player.hasEffect(MobEffects.DAMAGE_RESISTANCE), "the scroll cast Barkskin");
                check(mc.player.getMainHandItem().isEmpty(), "casting from the scroll used it up");
                check(ClientHooks.getCharge() >= chargeBeforeCast, "the scroll took no charge (" + chargeBeforeCast + " -> " + ClientHooks.getCharge() + ")");
                finish(mc);
            }
            default -> {
            }
        }
    }

    private static void xdotool(String args) {
        try {
            new ProcessBuilder("bash", "-c", "xdotool " + args).inheritIO().start().waitFor();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    private void check(boolean condition, String message) {
        results.add((condition ? "PASS " : "FAIL ") + message);
        failed |= !condition;
    }

    private void screenshot(Minecraft mc, String name) {
        Screenshot.grab(mc.gameDirectory, name + ".png", mc.getMainRenderTarget(), message -> {
        });
    }

    private void finish(Minecraft mc) {
        results.add(failed ? "RESULT FAIL" : "RESULT PASS");
        try {
            Files.write(Path.of(mc.gameDirectory.getPath(), "e2e-result.txt"), results);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
        mc.stop();
    }
}
