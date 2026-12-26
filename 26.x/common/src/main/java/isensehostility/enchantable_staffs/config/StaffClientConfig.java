package isensehostility.enchantable_staffs.config;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.minecraft.util.StringRepresentable;

/**
 * Balm reflection config for this player only: written to config/enchantable_staffs-client.toml
 * and never synced from the server.
 */
@Config(value = EnchantableStaffs.MOD_ID, type = "client")
public class StaffClientConfig {

    @Comment("The charge readout.")
    public Hud hud = new Hud();

    public static class Hud {
        @Comment("When the charge readout is shown. HOLDING_STAFF: while you hold a staff. NOT_FULL: also while your charge isn't full. ALWAYS: all the time. Valid values: HOLDING_STAFF, NOT_FULL, ALWAYS")
        public HudVisibility visibility = HudVisibility.HOLDING_STAFF;

        @Comment("Where the charge readout goes. ABOVE_HOTBAR moves up for extra rows of hearts. Valid values: ABOVE_HOTBAR, TOP_LEFT, TOP_RIGHT, BOTTOM_LEFT, BOTTOM_RIGHT")
        public HudPosition position = HudPosition.ABOVE_HOTBAR;

        @Comment("Moves the charge readout right by this many GUI pixels (negative: left).")
        public int offsetX = 0;

        @Comment("Moves the charge readout down by this many GUI pixels (negative: up).")
        public int offsetY = 0;

        @Comment("Marks on the charge bar what the spell on the staff in your hand costs.")
        public boolean showSpellCost = true;

        @Comment("While Elemental Efficiency lasts, shows next to the charge which element it makes cheaper.")
        public boolean showEfficientElement = true;
    }

    /** Balm only accepts enums that are {@link StringRepresentable}; values are written as their names. */
    public enum HudVisibility implements StringRepresentable {
        HOLDING_STAFF,
        NOT_FULL,
        ALWAYS;

        @Override
        public String getSerializedName() {
            return name();
        }
    }

    public enum HudPosition implements StringRepresentable {
        ABOVE_HOTBAR,
        TOP_LEFT,
        TOP_RIGHT,
        BOTTOM_LEFT,
        BOTTOM_RIGHT;

        @Override
        public String getSerializedName() {
            return name();
        }
    }
}
