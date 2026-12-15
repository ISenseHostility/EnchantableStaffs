package isensehostility.enchantable_staffs.mixin.client;

import isensehostility.enchantable_staffs.client.EnchantableStaffsClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    @Nullable
    public LocalPlayer player;

    @Shadow
    @Nullable
    public HitResult hitResult;

    @Inject(method = "startAttack", at = @At("HEAD"))
    private void enchantableStaffs$onLeftClick(CallbackInfoReturnable<Boolean> cir) {
        EnchantableStaffsClient.onStartAttack(this.player, this.hitResult);
    }
}
