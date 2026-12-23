package isensehostility.enchantable_staffs.spell;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

/**
 * Where a Warp staff takes its owner, stored on the staff as {@code enchantable_staffs:warp}
 * (the same tag older versions wrote, so saved points keep working).
 */
public record WarpPoint(ResourceLocation dimension, double x, double y, double z, @Nullable UUID owner) {
    private static final String TAG = "enchantable_staffs:warp";

    public Vec3 position() {
        return new Vec3(x, y, z);
    }

    /** The staff's warp point, or {@code null} when none was set. */
    @Nullable
    public static WarpPoint get(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains(TAG, Tag.TAG_COMPOUND)) {
            return null;
        }
        CompoundTag warp = tag.getCompound(TAG);
        ResourceLocation dimension = ResourceLocation.tryParse(warp.getString("dimension"));
        if (dimension == null) {
            return null;
        }
        UUID owner = warp.hasUUID("owner") ? warp.getUUID("owner") : null;
        return new WarpPoint(dimension, warp.getDouble("x"), warp.getDouble("y"), warp.getDouble("z"), owner);
    }

    public void set(ItemStack stack) {
        CompoundTag warp = new CompoundTag();
        warp.putString("dimension", dimension.toString());
        warp.putDouble("x", x);
        warp.putDouble("y", y);
        warp.putDouble("z", z);
        if (owner != null) {
            warp.putUUID("owner", owner);
        }
        stack.getOrCreateTag().put(TAG, warp);
    }
}
