package isensehostility.enchantable_staffs.advancement;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.JsonSyntaxException;
import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.ItemPredicate;
import net.minecraft.advancements.critereon.MinMaxBounds;
import net.minecraft.advancements.critereon.SerializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * The {@code enchantable_staffs:cast_spell} advancement trigger: it fires after a spell went off.
 * Every condition is optional:
 * <ul>
 *     <li>{@code spell}: the spell enchantment, a list of them or a {@code #tag}</li>
 *     <li>{@code element}: one of the spell's elements ({@code fire}, {@code ice}...)</li>
 *     <li>{@code cost}: the charge the cast took, an exact number or a range like {@code {"min": 500}}</li>
 *     <li>{@code item}: an item predicate for the staff it was cast with</li>
 * </ul>
 */
public class CastSpellTrigger extends SimpleCriterionTrigger<CastSpellTrigger.TriggerInstance> {
    public static final ResourceLocation ID = EnchantableStaffs.id("cast_spell");
    public static final CastSpellTrigger INSTANCE = new CastSpellTrigger();

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected TriggerInstance createInstance(JsonObject json, ContextAwarePredicate player, DeserializationContext context) {
        return TriggerInstance.fromJson(json, player);
    }

    /** After {@code player} cast {@code spell} with {@code staff}, spending {@code cost} charge. */
    public void trigger(ServerPlayer player, ItemStack staff, Enchantment spell, SpellType type, int cost) {
        trigger(player, instance -> instance.matches(staff, spell, type, cost));
    }

    public static class TriggerInstance extends AbstractCriterionTriggerInstance {
        /** Spell ids, or {@code null} for any spell. */
        @Nullable
        private final List<ResourceLocation> spells;
        @Nullable
        private final TagKey<Enchantment> spellTag;
        @Nullable
        private final Element element;
        private final MinMaxBounds.Ints cost;
        private final ItemPredicate item;

        public TriggerInstance(ContextAwarePredicate player, @Nullable List<ResourceLocation> spells, @Nullable TagKey<Enchantment> spellTag,
                               @Nullable Element element, MinMaxBounds.Ints cost, ItemPredicate item) {
            super(ID, player);
            this.spells = spells;
            this.spellTag = spellTag;
            this.element = element;
            this.cost = cost;
            this.item = item;
        }

        public static TriggerInstance fromJson(JsonObject json, ContextAwarePredicate player) {
            List<ResourceLocation> spells = null;
            TagKey<Enchantment> spellTag = null;
            JsonElement spell = json.get("spell");
            if (spell != null && spell.isJsonPrimitive() && spell.getAsString().startsWith("#")) {
                spellTag = TagKey.create(Registries.ENCHANTMENT, new ResourceLocation(spell.getAsString().substring(1)));
            } else if (spell != null) {
                spells = new ArrayList<>();
                for (JsonElement id : spell.isJsonArray() ? spell.getAsJsonArray() : List.of(spell)) {
                    spells.add(new ResourceLocation(GsonHelper.convertToString(id, "spell")));
                }
            }
            Element element = null;
            if (json.has("element")) {
                String name = GsonHelper.getAsString(json, "element");
                for (Element candidate : Element.values()) {
                    if (candidate.getSerializedName().equals(name)) {
                        element = candidate;
                    }
                }
                if (element == null) {
                    throw new JsonSyntaxException("Unknown element '" + name + "'");
                }
            }
            return new TriggerInstance(player, spells, spellTag, element, MinMaxBounds.Ints.fromJson(json.get("cost")), ItemPredicate.fromJson(json.get("item")));
        }

        public boolean matches(ItemStack staff, Enchantment spell, SpellType type, int cost) {
            ResourceLocation id = BuiltInRegistries.ENCHANTMENT.getKey(spell);
            if (spells != null && !spells.contains(id)) {
                return false;
            }
            if (spellTag != null && (id == null || BuiltInRegistries.ENCHANTMENT.getHolder(ResourceKey.create(Registries.ENCHANTMENT, id))
                    .map(holder -> !holder.is(spellTag)).orElse(true))) {
                return false;
            }
            return (element == null || type.hasElement(element)) && this.cost.matches(cost) && item.matches(staff);
        }

        @Override
        public JsonObject serializeToJson(SerializationContext context) {
            JsonObject json = super.serializeToJson(context);
            if (spellTag != null) {
                json.addProperty("spell", "#" + spellTag.location());
            } else if (spells != null) {
                JsonArray array = new JsonArray();
                spells.forEach(id -> array.add(new JsonPrimitive(id.toString())));
                json.add("spell", array);
            }
            if (element != null) {
                json.addProperty("element", element.getSerializedName());
            }
            if (!cost.isAny()) {
                json.add("cost", cost.serializeToJson());
            }
            if (item != ItemPredicate.ANY) {
                json.add("item", item.serializeToJson());
            }
            return json;
        }
    }
}
