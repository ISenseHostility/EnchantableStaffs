package isensehostility.enchantable_staffs.event;

import isensehostility.enchantable_staffs.charge.ChargeManager;
import isensehostility.enchantable_staffs.charge.ModifierLogic;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.entity.FriendlyMobs;
import isensehostility.enchantable_staffs.entity.StaffHitTracker;
import isensehostility.enchantable_staffs.entity.Summons;
import isensehostility.enchantable_staffs.item.StaffItem;
import isensehostility.enchantable_staffs.registry.ModEffects;
import isensehostility.enchantable_staffs.spell.SpectralWings;
import isensehostility.enchantable_staffs.spell.SpellFeedback;
import isensehostility.enchantable_staffs.spell.SpellTargets;
import isensehostility.enchantable_staffs.util.ModUtils;
import net.blay09.mods.balm.platform.event.callback.ConfigCallback;
import net.blay09.mods.balm.platform.event.callback.EntityCallback;
import net.blay09.mods.balm.platform.event.callback.LivingEntityCallback;
import net.blay09.mods.balm.platform.event.callback.ServerPlayerCallback;
import net.blay09.mods.balm.platform.event.callback.ServerTickCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.equine.SkeletonHorse;

public final class ModEvents {
    private ModEvents() {
    }

    public static void initialize() {
        ServerTickCallback.ServerPlayerTick.BEFORE.register(ModEvents::onPlayerTick);
        LivingEntityCallback.Damage.Before.EVENT.register(ModEvents::onLivingDamage);
        EntityCallback.AddedToLevel.EVENT.register((level, entity) -> {
            if (!level.isClientSide()) {
                FriendlyMobs.onEntityLoaded(entity);
                if (entity instanceof SkeletonHorse horse) {
                    Summons.onHorseLoaded(horse);
                }
            }
        });
        ServerPlayerCallback.Join.EVENT.register(player -> {
            ChargeManager.forget(player);
            ChargeManager.sync(player, true);
        });
        ServerPlayerCallback.Respawn.EVENT.register((oldPlayer, newPlayer) -> {
            ChargeManager.forget(newPlayer);
            ChargeManager.sync(newPlayer, true);
        });
        ServerPlayerCallback.Leave.EVENT.register(player -> {
            ChargeManager.forget(player);
            SpellFeedback.forget(player);
        });
        ConfigCallback.Loaded.EVENT.register(schema -> ModConfig.invalidate());
        ConfigCallback.Reloaded.EVENT.register(schema -> ModConfig.invalidate());
    }

    private static void onPlayerTick(ServerPlayer player) {
        ChargeManager.tick(player);
        SpectralWings.tick(player);
        Summons.dismissReplacedHorses();
    }

    /** Called from {@code ServerPlayerMixin} right before the player's death drops. */
    public static void onPlayerDeath(ServerPlayer player) {
        SpectralWings.onDeath(player);
        ChargeManager.onDeath(player);
    }

    private static float onLivingDamage(LivingEntity target, DamageSource source, float amount) {
        if (!target.level().isClientSide() && source.getEntity() instanceof ServerPlayer caster && SpellTargets.isSpell(source)) {
            SpellTargets.onHit(caster, target);
        }
        if (target.level().isClientSide() || !isMeleeHit(source) || !(source.getEntity() instanceof ServerPlayer attacker) || target == attacker) {
            return amount;
        }

        if (attacker.getMainHandItem().getItem() instanceof StaffItem) {
            ((StaffHitTracker) target).enchantableStaffs$markHitByStaff();
            ModifierLogic.onStaffHit(attacker, target);
        }

        MobEffectInstance critical = attacker.getEffect(ModEffects.CRITICAL);
        if (critical != null) {
            int level = critical.getAmplifier() + 1;
            if (attacker.getRandom().nextInt(6) < level) {
                amount = amount * 1.5F + level * 1.2F;
                ServerLevel serverLevel = attacker.level();
                ModUtils.particlesAtEyes(serverLevel, ParticleTypes.CRIT, target);
                ModUtils.particlesAtEyes(serverLevel, ParticleTypes.END_ROD, attacker);
                ModUtils.soundAt(serverLevel, attacker, SoundEvents.PLAYER_ATTACK_CRIT);
            }
        }
        return amount;
    }

    /**
     * A player's own melee hit. Spell damage also names the player as the direct source (breath,
     * Turn Undead, explosions), so the damage type tells them apart, not the source.
     */
    private static boolean isMeleeHit(DamageSource source) {
        return source.is(DamageTypeTags.IS_PLAYER_ATTACK) && source.getDirectEntity() == source.getEntity();
    }
}
