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
import net.blay09.mods.balm.api.event.BalmEvents;
import net.blay09.mods.balm.api.event.ConfigLoadedEvent;
import net.blay09.mods.balm.api.event.ConfigReloadedEvent;
import net.blay09.mods.balm.api.event.EntityAddedEvent;
import net.blay09.mods.balm.api.event.LivingDamageEvent;
import net.blay09.mods.balm.api.event.PlayerLoginEvent;
import net.blay09.mods.balm.api.event.PlayerLogoutEvent;
import net.blay09.mods.balm.api.event.PlayerRespawnEvent;
import net.blay09.mods.balm.api.event.TickPhase;
import net.blay09.mods.balm.api.event.TickType;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.horse.SkeletonHorse;

public final class ModEvents {
    private ModEvents() {
    }

    public static void initialize(BalmEvents events) {
        events.onTickEvent(TickType.ServerPlayer, TickPhase.Start, ModEvents::onPlayerTick);
        events.onEvent(LivingDamageEvent.class, ModEvents::onLivingDamage);
        events.onEvent(EntityAddedEvent.class, event -> {
            if (!event.getLevel().isClientSide) {
                FriendlyMobs.onEntityLoaded(event.getEntity());
                if (event.getEntity() instanceof SkeletonHorse horse) {
                    Summons.onHorseLoaded(horse);
                }
            }
        });
        events.onEvent(PlayerLoginEvent.class, event -> {
            ChargeManager.forget(event.getPlayer());
            ChargeManager.sync(event.getPlayer(), true);
        });
        events.onEvent(PlayerRespawnEvent.class, event -> {
            ChargeManager.forget(event.getNewPlayer());
            ChargeManager.sync(event.getNewPlayer(), true);
        });
        events.onEvent(PlayerLogoutEvent.class, event -> {
            ChargeManager.forget(event.getPlayer());
            SpellFeedback.forget(event.getPlayer());
        });
        events.onEvent(ConfigLoadedEvent.class, event -> ModConfig.invalidate());
        events.onEvent(ConfigReloadedEvent.class, event -> ModConfig.invalidate());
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

    private static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity target = event.getEntity();
        DamageSource source = event.getDamageSource();
        if (!target.level().isClientSide && source.getEntity() instanceof ServerPlayer caster && SpellTargets.isSpell(source)) {
            SpellTargets.onHit(caster, target);
        }
        if (target.level().isClientSide || !isMeleeHit(source) || !(source.getEntity() instanceof ServerPlayer attacker) || target == attacker) {
            return;
        }

        if (attacker.getMainHandItem().getItem() instanceof StaffItem) {
            ((StaffHitTracker) target).enchantableStaffs$markHitByStaff();
            ModifierLogic.onStaffHit(attacker, target);
        }

        MobEffectInstance critical = attacker.getEffect(ModEffects.CRITICAL.get());
        if (critical != null) {
            int level = critical.getAmplifier() + 1;
            if (attacker.getRandom().nextInt(6) < level) {
                event.setDamageAmount(event.getDamageAmount() * 1.5F + level * 1.2F);
                ServerLevel serverLevel = attacker.serverLevel();
                ModUtils.particlesAtEyes(serverLevel, ParticleTypes.CRIT, target);
                ModUtils.particlesAtEyes(serverLevel, ParticleTypes.END_ROD, attacker);
                ModUtils.soundAt(serverLevel, attacker, SoundEvents.PLAYER_ATTACK_CRIT);
            }
        }
    }

    /**
     * A player's own melee hit. Spell damage also names the player as the direct source (breath,
     * Turn Undead, explosions), so the damage type tells them apart, not the source.
     */
    private static boolean isMeleeHit(DamageSource source) {
        return source.is(DamageTypes.PLAYER_ATTACK) && source.getDirectEntity() == source.getEntity();
    }
}
