package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.block.ConjuredIceBlock;
import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.block.BalmBlocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    /** Ice Wall's temporary ice. It has no item. */
    public static DeferredObject<Block> CONJURED_ICE;

    private ModBlocks() {
    }

    public static void initialize(BalmBlocks blocks) {
        CONJURED_ICE = blocks.registerBlock(id -> new ConjuredIceBlock(BlockBehaviour.Properties.of()
                .sound(SoundType.GLASS)
                .pushReaction(PushReaction.BLOCK)
                .mapColor(MapColor.ICE)
                .strength(1.0F)
                .friction(0.98F)
                .isValidSpawn((state, level, pos, type) -> false)
                .noLootTable()
                .randomTicks()), EnchantableStaffs.id("conjured_ice"));
    }
}
