package isensehostility.enchantable_staffs.spell;

import com.mojang.serialization.Codec;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.StringRepresentable;

import java.util.Locale;

/**
 * Spell elements. Ids are stable: they are stored on players and sent over the network.
 */
public enum Element implements StringRepresentable {
    NATURE(0, ChatFormatting.DARK_GREEN),
    FIRE(1, ChatFormatting.RED),
    ENDER(2, ChatFormatting.DARK_PURPLE),
    WATER(3, ChatFormatting.BLUE),
    ICE(4, ChatFormatting.AQUA),
    LIGHTNING(5, ChatFormatting.GRAY),
    PURE(6, ChatFormatting.WHITE),
    UNDEAD(7, ChatFormatting.DARK_RED),
    SUMMON(8, ChatFormatting.LIGHT_PURPLE),
    NONE(9, ChatFormatting.DARK_GRAY);

    /** By name, for data packs (the {@code element} of the cast_spell advancement trigger). */
    public static final Codec<Element> CODEC = StringRepresentable.fromEnum(Element::values);

    private static final Element[] BY_ID = new Element[values().length];

    static {
        for (Element element : values()) {
            BY_ID[element.id] = element;
        }
    }

    private final int id;
    private final ChatFormatting color;

    Element(int id, ChatFormatting color) {
        this.id = id;
        this.color = color;
    }

    public int getId() {
        return id;
    }

    public ChatFormatting getColor() {
        return color;
    }

    @Override
    public String getSerializedName() {
        return name().toLowerCase(Locale.ROOT);
    }

    /** A new component every call: callers are free to style it. */
    public MutableComponent getDisplayName() {
        return Component.translatable("element.enchantable_staffs.name." + getSerializedName());
    }

    public static Element byId(int id) {
        return id >= 0 && id < BY_ID.length ? BY_ID[id] : NONE;
    }

    public static Element byName(String name) {
        if (name == null) {
            return null;
        }
        String key = name.trim().toLowerCase(Locale.ROOT);
        for (Element element : values()) {
            if (element.getSerializedName().equals(key)) {
                return element;
            }
        }
        return null;
    }
}
