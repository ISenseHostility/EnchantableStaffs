package isensehostility.enchantable_staffs.spell;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

/**
 * Staff modifiers, applied in a smithing table. Ids are stored on the staff
 * (tag {@value #TAG}) and drive the item model override predicate.
 */
public enum StaffModifier {
    NONE(0, Items.BARRIER),
    COLD_AFFINITY(1, Items.BLUE_ICE),
    HEAT_AFFINITY(2, Items.SHROOMLIGHT),
    GLUTTONY(3, Items.CAKE),
    GREED(4, Items.EMERALD_BLOCK),
    ENVY(5, Items.ENDER_EYE);

    public static final String TAG = "staff_modifier";

    private static final StaffModifier[] BY_ID = new StaffModifier[values().length];

    static {
        for (StaffModifier modifier : values()) {
            BY_ID[modifier.id] = modifier;
        }
    }

    private final int id;
    private final Item material;

    StaffModifier(int id, Item material) {
        this.id = id;
        this.material = material;
    }

    public int getId() {
        return id;
    }

    public Item getMaterial() {
        return material;
    }

    public MutableComponent getDisplayName() {
        return Component.translatable("modifier.staff." + name().toLowerCase(Locale.ROOT));
    }

    /** What the modifier does, for the tooltip. */
    public String getDescriptionKey() {
        return "modifier.staff." + name().toLowerCase(Locale.ROOT) + ".description";
    }

    public static StaffModifier byId(int id) {
        return id >= 0 && id < BY_ID.length ? BY_ID[id] : NONE;
    }

    public static StaffModifier byMaterial(Item item) {
        for (StaffModifier modifier : values()) {
            if (modifier.material == item) {
                return modifier;
            }
        }
        return null;
    }

    /** The modifier on a stack, or {@link #NONE}. */
    public static StaffModifier get(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? NONE : byId(tag.getInt(TAG));
    }

    public static void set(ItemStack stack, StaffModifier modifier) {
        if (modifier == NONE) {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(TAG);
                if (tag.isEmpty()) {
                    stack.setTag(null);
                }
            }
        } else {
            stack.getOrCreateTag().putInt(TAG, modifier.id);
        }
    }
}
