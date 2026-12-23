package isensehostility.enchantable_staffs.charge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.io.IOException;
import java.io.Reader;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Charge a Greed staff gets per item, from data packs: every JSON file in
 * {@code data/<namespace>/enchantable_staffs/greed_values/}. A file maps item ids and
 * {@code #item_tags} to an amount of charge:
 * <pre>{ "values": { "minecraft:diamond": 5, "#c:ingots/tin": 2 } }</pre>
 * An item listed by id gets that value; otherwise it gets the highest value of the tags it is in.
 * When several files list the same item or tag, the highest value counts. To change or remove the
 * defaults, a data pack overrides {@code enchantable_staffs:enchantable_staffs/greed_values/vanilla.json}.
 * Ids of items that don't exist (a mod that isn't installed) are skipped.
 */
public final class GreedValues {
    public static final String DIRECTORY = "enchantable_staffs/greed_values";

    private static volatile Map<Item, Integer> items = Map.of();
    private static volatile Map<TagKey<Item>, Integer> tags = Map.of();

    private GreedValues() {
    }

    /** Charge one of this item gives a Greed staff, or 0 if it isn't worth anything. */
    public static int value(ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }
        Integer value = items.get(stack.getItem());
        if (value != null) {
            return value;
        }
        int best = 0;
        for (Map.Entry<TagKey<Item>, Integer> entry : tags.entrySet()) {
            if (entry.getValue() > best && stack.is(entry.getKey())) {
                best = entry.getValue();
            }
        }
        return best;
    }

    /** Reads every Greed value file. Runs on every data pack (re)load. */
    public static void reload(ResourceManager resources) {
        Map<Item, Integer> newItems = new HashMap<>();
        Map<TagKey<Item>, Integer> newTags = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, Resource> file : FileToIdConverter.json(DIRECTORY).listMatchingResources(resources).entrySet()) {
            try (Reader reader = file.getValue().openAsReader()) {
                JsonObject values = GsonHelper.getAsJsonObject(GsonHelper.parse(reader), "values");
                for (Map.Entry<String, JsonElement> entry : values.entrySet()) {
                    String key = entry.getKey();
                    int value = GsonHelper.convertToInt(entry.getValue(), key);
                    if (value < 0) {
                        EnchantableStaffs.LOGGER.warn("Greed value of {} in {} is negative, skipped", key, file.getKey());
                        continue;
                    }
                    if (key.startsWith("#")) {
                        newTags.merge(TagKey.create(Registries.ITEM, ResourceLocation.parse(key.substring(1))), value, Math::max);
                    } else {
                        BuiltInRegistries.ITEM.getOptional(ResourceLocation.parse(key))
                                .ifPresent(item -> newItems.merge(item, value, Math::max));
                    }
                }
            } catch (IOException | RuntimeException e) {
                EnchantableStaffs.LOGGER.error("Couldn't read Greed values from {}", file.getKey(), e);
            }
        }
        items = Map.copyOf(newItems);
        tags = Map.copyOf(newTags);
        EnchantableStaffs.LOGGER.debug("Loaded Greed values for {} items and {} tags", newItems.size(), newTags.size());
    }
}
