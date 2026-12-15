package isensehostility.enchantable_staffs.mixin;

import isensehostility.enchantable_staffs.event.ModEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs before death drops on every loader (and after totems had their chance).
 */
@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "die", at = @At("HEAD"))
    private void enchantableStaffs$onDeath(DamageSource source, CallbackInfo ci) {
        ModEvents.onPlayerDeath((ServerPlayer) (Object) this);
    }
}
