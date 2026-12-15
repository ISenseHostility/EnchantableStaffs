package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.spell.SpellEnchantments;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.minecraft.world.item.trading.MerchantOffer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Librarians don't sell books of spells switched off in the config: such an
 * offer is rolled again (a few times at most).
 */
@Mixin(targets = "net.minecraft.world.entity.npc.VillagerTrades$EnchantBookForEmeralds")
public abstract class EnchantBookForEmeraldsMixin implements VillagerTrades.ItemListing {
    @Unique
    private static final int ENCHANTABLE_STAFFS$MAX_REROLLS = 16;

    @Unique
    private static int enchantableStaffs$rerolls;

    @Inject(method = "getOffer", at = @At("RETURN"), cancellable = true)
    private void enchantableStaffs$rerollDisabledSpells(Entity trader, RandomSource random, CallbackInfoReturnable<MerchantOffer> cir) {
        MerchantOffer offer = cir.getReturnValue();
        if (offer == null || enchantableStaffs$rerolls >= ENCHANTABLE_STAFFS$MAX_REROLLS
                || !SpellEnchantments.hasDisabledSpell(offer.getResult())) {
            return;
        }
        enchantableStaffs$rerolls++;
        try {
            cir.setReturnValue(getOffer(trader, random));
        } finally {
            enchantableStaffs$rerolls--;
        }
    }
}
