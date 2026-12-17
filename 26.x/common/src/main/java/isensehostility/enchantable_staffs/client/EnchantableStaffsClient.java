package isensehostility.enchantable_staffs.client;

import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.network.StaffLeftClickMessage;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.blay09.mods.balm.Balm;
import net.blay09.mods.balm.client.BalmClientRegistrars;
import net.blay09.mods.balm.client.platform.event.callback.RenderCallback;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

/**
 * Client setup. Staff textures per modifier and the glowing enchanted scroll are
 * picked by the item model definitions in assets/enchantable_staffs/items.
 */
public final class EnchantableStaffsClient {
    private EnchantableStaffsClient() {
    }

    public static void initialize(BalmClientRegistrars registrars) {
        ClientHooks.markClient();
        RenderCallback.Gui.AFTER.register(ChargeHud::onGuiDraw);
    }

    /** Left click with a Gluttony/Greed staff asks the server to feed it the off-hand item. */
    public static void onStartAttack(LocalPlayer player, HitResult hitResult) {
        if (player == null || hitResult != null && hitResult.getType() == HitResult.Type.ENTITY) {
            return;
        }
        ItemStack staff = player.getMainHandItem();
        if (!(staff.getItem() instanceof StaffItem) || player.getOffhandItem().isEmpty()) {
            return;
        }
        StaffModifier modifier = StaffModifier.get(staff);
        if (modifier == StaffModifier.GLUTTONY || modifier == StaffModifier.GREED) {
            Balm.networking().sendToServer(StaffLeftClickMessage.INSTANCE);
        }
    }
}
