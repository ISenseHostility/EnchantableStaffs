package isensehostility.enchantable_staffs.client;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.mixin.client.ItemPropertiesInvoker;
import isensehostility.enchantable_staffs.network.StaffLeftClickMessage;
import isensehostility.enchantable_staffs.registry.ModItems;
import isensehostility.enchantable_staffs.spell.StaffModifier;
import net.blay09.mods.balm.api.Balm;
import net.blay09.mods.balm.api.DeferredObject;
import net.blay09.mods.balm.api.event.client.GuiDrawEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

public final class EnchantableStaffsClient {
    private EnchantableStaffsClient() {
    }

    public static void initialize() {
        ClientHooks.markClient();
        Balm.getEvents().onEvent(GuiDrawEvent.Post.class, ChargeHud::onGuiDraw);
    }

    /** Model predicates; call once items exist (Fabric: client init, Forge: client setup). */
    public static void registerItemProperties() {
        for (DeferredObject<Item> staff : ModItems.STAFFS) {
            ItemPropertiesInvoker.enchantableStaffs$register(staff.get(), EnchantableStaffs.id("modifier"),
                    (stack, level, entity, seed) -> StaffModifier.get(stack).getId());
        }
        ItemPropertiesInvoker.enchantableStaffs$register(ModItems.SCROLL.get(), EnchantableStaffs.id("scroll_enchanted"),
                (stack, level, entity, seed) -> stack.isEnchanted() ? 1.0F : 0.0F);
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
            Balm.getNetworking().sendToServer(StaffLeftClickMessage.INSTANCE);
        }
    }
}
