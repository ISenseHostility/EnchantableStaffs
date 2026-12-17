package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.item.ScrollApplication;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.inventory.ItemCombinerMenu;
import net.minecraft.world.inventory.ItemCombinerMenuSlotDefinition;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Staff + enchanted scroll = staff with the scroll's spell. One scroll is used
 * up per craft, and the staff may already carry non-spell enchantments.
 */
@Mixin(AnvilMenu.class)
public abstract class AnvilMenuMixin extends ItemCombinerMenu {
    @Shadow
    @Final
    private DataSlot cost;

    @Shadow
    private int repairItemCountCost;

    @Shadow
    private String itemName;

    private AnvilMenuMixin(MenuType<?> type, int containerId, Inventory inventory, ContainerLevelAccess access, ItemCombinerMenuSlotDefinition slots) {
        super(type, containerId, inventory, access, slots);
    }

    @Inject(method = "createResult", at = @At("HEAD"), cancellable = true)
    private void enchantableStaffs$applyScroll(CallbackInfo ci) {
        ItemStack staff = this.inputSlots.getItem(0);
        ItemStack scroll = this.inputSlots.getItem(1);
        if (!ScrollApplication.applies(staff, scroll)) {
            return;
        }
        ci.cancel();

        ItemStack result = ScrollApplication.apply(staff, scroll);
        if (result.isEmpty()) {
            this.resultSlots.setItem(0, ItemStack.EMPTY);
            this.cost.set(0);
            this.repairItemCountCost = 0;
            return;
        }

        if (this.itemName == null || StringUtil.isBlank(this.itemName)) {
            if (staff.has(DataComponents.CUSTOM_NAME)) {
                result.remove(DataComponents.CUSTOM_NAME);
            }
        } else if (!this.itemName.equals(staff.getHoverName().getString())) {
            result.set(DataComponents.CUSTOM_NAME, Component.literal(this.itemName));
        }

        this.resultSlots.setItem(0, result);
        this.cost.set(ScrollApplication.XP_COST);
        this.repairItemCountCost = 1;
        this.broadcastChanges();
    }
}
