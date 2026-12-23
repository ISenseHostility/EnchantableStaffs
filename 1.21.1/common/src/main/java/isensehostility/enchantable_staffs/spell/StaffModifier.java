package isensehostility.enchantable_staffs.spell;

import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import isensehostility.enchantable_staffs.registry.ModComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Locale;

/**
 * Staff modifiers, applied in a smithing table. Stored on the staff in the
 * {@code enchantable_staffs:staff_modifier} component; the id drives the item
 * model override predicate.
 */
public enum StaffModifier implements StringRepresentable {
    NONE(0, Items.BARRIER),
    COLD_AFFINITY(1, Items.BLUE_ICE),
    HEAT_AFFINITY(2, Items.SHROOMLIGHT),
    GLUTTONY(3, Items.CAKE),
    GREED(4, Items.EMERALD_BLOCK),
    ENVY(5, Items.ENDER_EYE);

    public static final Codec<StaffModifier> CODEC = StringRepresentable.fromEnum(StaffModifier::values);
    public static final StreamCodec<ByteBuf, StaffModifier> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(StaffModifier::byId, StaffModifier::getId);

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

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    public MutableComponent getDisplayName() {
        return Component.translatable("modifier.staff." + getSerializedName());
    }

    /** What the modifier does, for the tooltip. */
    public String getDescriptionKey() {
        return "modifier.staff." + getSerializedName() + ".description";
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
        return stack.getOrDefault(ModComponents.staffModifier(), NONE);
    }

    public static void set(ItemStack stack, StaffModifier modifier) {
        if (modifier == NONE) {
            stack.remove(ModComponents.staffModifier());
        } else {
            stack.set(ModComponents.staffModifier(), modifier);
        }
    }
}
