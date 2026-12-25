package isensehostility.enchantable_staffs.viewer.rei;

import isensehostility.enchantable_staffs.registry.ModItems;
import me.shedaniel.rei.api.common.entry.comparison.EntryComparator;
import me.shedaniel.rei.api.common.entry.comparison.ItemComparatorRegistry;
import me.shedaniel.rei.api.common.plugins.REICommonPlugin;

/** The part of the REI plugin that both sides run. */
public class StaffsReiCommonPlugin implements REICommonPlugin {
    /** Every spell's scroll is an item of its own. */
    @Override
    public void registerItemComparators(ItemComparatorRegistry registry) {
        registry.register(EntryComparator.itemComponents(), ModItems.SCROLL.asItem());
    }
}
