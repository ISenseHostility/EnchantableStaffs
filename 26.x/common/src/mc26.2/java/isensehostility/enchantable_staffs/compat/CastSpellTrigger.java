package isensehostility.enchantable_staffs.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import isensehostility.enchantable_staffs.spell.Element;
import isensehostility.enchantable_staffs.spell.SpellType;
import net.minecraft.advancements.predicates.ContextAwarePredicate;
import net.minecraft.advancements.predicates.ItemPredicate;
import net.minecraft.advancements.predicates.MinMaxBounds;
import net.minecraft.advancements.predicates.entity.EntityPredicate;
import net.minecraft.advancements.triggers.SimpleCriterionTrigger;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.RegistryCodecs;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.Optional;

/**
 * The {@code enchantable_staffs:cast_spell} advancement trigger, for Minecraft 26.2: it fires after a
 * spell went off. Every condition is optional:
 * <ul>
 *     <li>{@code spell}: the spell enchantment, a list of them or a {@code #tag}</li>
 *     <li>{@code element}: one of the spell's elements ({@code fire}, {@code ice}...)</li>
 *     <li>{@code cost}: the charge the cast took, an exact number or a range like {@code {"min": 500}}</li>
 *     <li>{@code item}: an item predicate for the staff it was cast with</li>
 * </ul>
 * The advancement classes moved between the 26.x versions, so each one has its own copy.
 */
public class CastSpellTrigger extends SimpleCriterionTrigger<CastSpellTrigger.TriggerInstance> {
    public static final CastSpellTrigger INSTANCE = new CastSpellTrigger();

    @Override
    public Codec<TriggerInstance> codec() {
        return TriggerInstance.CODEC;
    }

    /** After {@code player} cast {@code spell} with {@code staff}, spending {@code cost} charge. */
    public void trigger(ServerPlayer player, ItemStack staff, Holder<Enchantment> spell, SpellType type, int cost) {
        trigger(player, instance -> instance.matches(staff, spell, type, cost));
    }

    public record TriggerInstance(Optional<ContextAwarePredicate> player, Optional<HolderSet<Enchantment>> spell,
                                  Optional<Element> element, MinMaxBounds.Ints cost, Optional<ItemPredicate> item)
            implements SimpleCriterionTrigger.SimpleInstance {
        public static final Codec<TriggerInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                EntityPredicate.ADVANCEMENT_CODEC.optionalFieldOf("player").forGetter(TriggerInstance::player),
                RegistryCodecs.homogeneousList(Registries.ENCHANTMENT).optionalFieldOf("spell").forGetter(TriggerInstance::spell),
                Element.CODEC.optionalFieldOf("element").forGetter(TriggerInstance::element),
                MinMaxBounds.Ints.CODEC.optionalFieldOf("cost", MinMaxBounds.Ints.ANY).forGetter(TriggerInstance::cost),
                ItemPredicate.CODEC.optionalFieldOf("item").forGetter(TriggerInstance::item)
        ).apply(instance, TriggerInstance::new));

        public boolean matches(ItemStack staff, Holder<Enchantment> spell, SpellType type, int cost) {
            return this.spell.map(spells -> spells.contains(spell)).orElse(true)
                    && this.element.map(type::hasElement).orElse(true)
                    && this.cost.matches(cost)
                    && this.item.map(predicate -> predicate.test(staff)).orElse(true);
        }
    }
}
