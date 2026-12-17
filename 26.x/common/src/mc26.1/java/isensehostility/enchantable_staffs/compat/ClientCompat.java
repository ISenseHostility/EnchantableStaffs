package isensehostility.enchantable_staffs.compat;

import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import org.jspecify.annotations.Nullable;

/** Client-side parts of the Minecraft API that differ between the 26.x versions, for Minecraft 26.1 to 26.1.2. See {@link Compat}. */
public final class ClientCompat {
    private ClientCompat() {
    }

    /** Whether the player hid the HUD (F1). */
    public static boolean isHudHidden(Minecraft minecraft) {
        return minecraft.options.hideGui;
    }

    /** Opens {@code screen}, or closes the open one when null. */
    public static void setScreen(Minecraft minecraft, @Nullable Screen screen) {
        minecraft.setScreen(screen);
    }

    /** What the game draws to; screenshots are taken from it. */
    public static RenderTarget mainRenderTarget(Minecraft minecraft) {
        return minecraft.getMainRenderTarget();
    }
}
