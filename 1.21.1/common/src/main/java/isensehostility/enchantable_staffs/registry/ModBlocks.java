package isensehostility.enchantable_staffs.registry;

import isensehostility.enchantable_staffs.block.ConjuredIceBlock;
import net.blay09.mods.balm.core.BalmRegistrars;
import net.blay09.mods.balm.world.level.block.DeferredBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class ModBlocks {
    /** Ice Wall's temporary ice. It has no item. */
    public static DeferredBlock CONJURED_ICE;

    private ModBlocks() {
    }

    public static void initialize(BalmRegistrars registrars) {
        registrars.blocks(blocks -> CONJURED_ICE = blocks.register("conjured_ice", ConjuredIceBlock::new, properties -> properties
                .sound(SoundType.GLASS)
                .pushReaction(PushReaction.BLOCK)
                .mapColor(MapColor.ICE)
                .strength(1.0F)
                .friction(0.98F)
                .isValidSpawn((state, level, pos, type) -> false)
                .noLootTable()
                .randomTicks()).asDeferredBlock());
    }
}
