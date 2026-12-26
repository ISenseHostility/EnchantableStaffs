package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.config.StaffConfig;
import net.minecraft.ChatFormatting;
import isensehostility.enchantable_staffs.registry.ModEnchantments;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Predicate;

import static isensehostility.enchantable_staffs.spell.Element.*;

/**
 * Every spell the mod adds, with its elements, config hooks and behaviour.
 * The matching enchantment is data-driven: {@code data/enchantable_staffs/enchantment/<id>.json}.
 */
public enum SpellType {
    TELEPORT("teleport", 1, c -> c.teleport, s -> s.teleport, Spells::teleport, ENDER),
    CREATE_WATER("create_water", 1, c -> c.createWater, s -> s.createWater, Spells::createWater, WATER),
    CREATE_LAVA("create_lava", 1, c -> c.createLava, s -> s.createLava, Spells::createLava, FIRE),
    LIGHTNING_BOLT("lightning_bolt", 1, c -> c.lightningBolt, s -> s.lightningBolt, Spells::lightningBolt, LIGHTNING),
    FIREBALL("fireball", 2, c -> c.fireball, s -> s.fireball, Spells::fireball, FIRE),
    DRACONIC_FIREBALL("draconic_fireball", 2, c -> c.draconicFireball, s -> s.draconicFireball, Spells::draconicFireball, FIRE, ENDER),
    FLAME_BREATH("flame_breath", 1, c -> c.flameBreath, s -> s.flameBreath, Spells::flameBreath, FIRE),
    FREEZE_BREATH("freeze_breath", 1, c -> c.freezeBreath, s -> s.freezeBreath, Spells::freezeBreath, ICE),
    DRAGON_BREATH("dragon_breath", 1, c -> c.dragonBreath, s -> s.dragonBreath, Spells::dragonBreath, ENDER),
    AREA_HEAL("area_heal", 1, c -> c.areaHeal, s -> s.areaHeal, Spells::areaHeal, PURE),
    CLEANSING("cleansing", 1, c -> c.cleansing, s -> s.cleansing, Spells::cleansing, PURE),
    EXPLOSION("explosion", 5, c -> c.explosion, s -> s.explosion, Spells::explosion, NONE) {
        @Override
        public String getSpecialTooltip() {
            return "tooltip.enchantable_staffs.special.explosion";
        }

        @Override
        public ChatFormatting getSpecialTooltipColor() {
            return ChatFormatting.RED;
        }
    },
    CURE_ILLNESS("cure_illness", 1, c -> c.cureIllness, s -> s.cureIllness, Spells::cureIllness, PURE),
    CRITICAL("critical", 4, c -> c.critical, s -> s.critical, Spells::critical, NONE),
    WEATHER_ALTERATION("weather_alteration", 1, c -> c.weatherAlteration, s -> s.weatherAlteration, Spells::weatherAlteration, WATER, LIGHTNING, FIRE) {
        @Override
        public String getSpecialTooltip() {
            return "tooltip.enchantable_staffs.special.weather_alteration";
        }

        @Override
        public ChatFormatting getSpecialTooltipColor() {
            return ChatFormatting.GOLD;
        }
    },
    LIGHTNING_CIRCLE("lightning_circle", 1, c -> c.lightningCircle, s -> s.lightningCircle, Spells::lightningCircle, LIGHTNING),
    RING_OF_FIRE("ring_of_fire", 1, c -> c.ringOfFire, s -> s.ringOfFire, Spells::ringOfFire, FIRE),
    HEAL("heal", 2, c -> c.heal, s -> s.heal, Spells::heal, PURE),
    GREATER_HEAL("greater_heal", 1, c -> c.greaterHeal, s -> s.greaterHeal, Spells::greaterHeal, PURE),
    GLOW("glow", 1, c -> c.glow, s -> s.glow, Spells::glow, PURE),
    TURN_UNDEAD("turn_undead", 3, c -> c.turnUndead, s -> s.turnUndead, Spells::turnUndead, PURE),
    GILLS("gills", 1, c -> c.gills, s -> s.gills, Spells::gills, WATER),
    WARP("warp", 1, c -> c.warp, s -> s.warp, Spells::warp, ENDER),
    SUMMON_SKELETON_HORSE("summon_skeleton_horse", 1, c -> c.summonSkeletonHorse, s -> s.summonSkeletonHorse, Spells::summonSkeletonHorse, SUMMON, UNDEAD),
    NECROMANCY("necromancy", 1, c -> c.necromancy, s -> s.necromancy, Spells::necromancy, UNDEAD),
    MAGICAL_STRENGTHENING("magical_strengthening_staff", 4, c -> c.magicalStrengthening, s -> s.magicalStrengthening, Spells::magicalStrengthening, NONE),
    SPECTRAL_WINGS("spectral_wings", 1, c -> c.spectralWings, s -> s.spectralWings, Spells::spectralWings, ENDER),
    ELEMENTAL_EFFICIENCY("elemental_efficiency", 2, c -> c.elementalEfficiency, s -> s.elementalEfficiency, Spells::elementalEfficiency, NONE),
    WITHER_SKULL("wither_skull", 1, c -> c.witherSkull, s -> s.witherSkull, Spells::witherSkull, UNDEAD),
    HEALING_RAY("healing_ray", 1, c -> c.healingRay, s -> s.healingRay, Spells::healingRay, PURE),
    GARDEN_GROWTH("garden_growth", 1, c -> c.gardenGrowth, s -> s.gardenGrowth, Spells::gardenGrowth, NATURE),
    BITE("bite", 1, c -> c.bite, s -> s.bite, Spells::bite, SUMMON),
    RING_OF_FANGS("ring_of_fangs", 1, c -> c.ringOfFangs, s -> s.ringOfFangs, Spells::ringOfFangs, SUMMON),
    SUMMON_VEX("summon_vex", 1, c -> c.summonVex, s -> s.summonVex, Spells::summonVex, SUMMON),
    EVOKER_FANGS("evoker_fangs", 1, c -> c.evokerFangs, s -> s.evokerFangs, Spells::evokerFangs, SUMMON),
    CONVERSION("conversion", 1, c -> c.conversion, s -> s.conversion, Spells::conversion, UNDEAD),
    FROST_NOVA("frost_nova", 1, c -> c.frostNova, s -> s.frostNova, Spells::frostNova, ICE),
    ICE_SHARD("ice_shard", 3, c -> c.iceShard, s -> s.iceShard, Spells::iceShard, ICE),
    ICE_WALL("ice_wall", 1, c -> c.iceWall, s -> s.iceWall, Spells::iceWall, ICE),
    ENTANGLE("entangle", 1, c -> c.entangle, s -> s.entangle, Spells::entangle, NATURE),
    BARKSKIN("barkskin", 2, c -> c.barkskin, s -> s.barkskin, Spells::barkskin, NATURE),
    HARVEST("harvest", 1, c -> c.harvest, s -> s.harvest, Spells::harvest, NATURE);

    private static final String DESCRIPTION_PREFIX = "enchantment.enchantable_staffs.";
    private static final Map<String, SpellType> BY_ID = new HashMap<>();

    static {
        for (SpellType type : values()) {
            BY_ID.put(type.id, type);
        }
    }

    private final String id;
    private final ResourceKey<Enchantment> key;
    private final int maxLevel;
    private final Function<StaffConfig.ChargeCosts, Integer> chargeCost;
    private final Predicate<StaffConfig.Spells> enabled;
    private final Spell spell;
    private final Element[] elements;

    SpellType(String id, int maxLevel,
              Function<StaffConfig.ChargeCosts, Integer> chargeCost, Predicate<StaffConfig.Spells> enabled,
              Spell spell, Element... elements) {
        this.id = id;
        this.key = ModEnchantments.key(id);
        this.maxLevel = maxLevel;
        this.chargeCost = chargeCost;
        this.enabled = enabled;
        this.spell = spell;
        this.elements = elements;
    }

    public String getId() {
        return id;
    }

    public ResourceKey<Enchantment> getKey() {
        return key;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public Element[] getElements() {
        return elements;
    }

    public boolean hasElement(Element element) {
        for (Element e : elements) {
            if (e == element) {
                return true;
            }
        }
        return false;
    }

    public Spell getSpell() {
        return spell;
    }

    /** Base charge cost from the (server-synced) config. */
    public int getBaseChargeCost() {
        return Math.max(0, chargeCost.apply(ModConfig.get().chargeCosts));
    }

    public boolean isEnabled() {
        return enabled.test(ModConfig.get().enabledSpells);
    }

    /** Translation key of the Ctrl tooltip easter egg, if any. */
    public String getSpecialTooltip() {
        return null;
    }

    public ChatFormatting getSpecialTooltipColor() {
        return ChatFormatting.GRAY;
    }

    /** The spell an enchantment holder stands for, or {@code null}. */
    public static SpellType of(Holder<Enchantment> enchantment) {
        return enchantment.unwrapKey()
                .filter(key -> key.identifier().getNamespace().equals(EnchantableStaffs.MOD_ID))
                .map(key -> BY_ID.get(key.identifier().getPath()))
                .orElse(null);
    }

    /**
     * The spell an enchantment stands for, or {@code null}. For code that only has the
     * enchantment itself (no holder): spells are recognised by their description key.
     */
    public static SpellType of(Enchantment enchantment) {
        Component description = enchantment.description();
        if (description.getContents() instanceof TranslatableContents translatable && translatable.getKey().startsWith(DESCRIPTION_PREFIX)) {
            return BY_ID.get(translatable.getKey().substring(DESCRIPTION_PREFIX.length()));
        }
        return null;
    }

    public static SpellType byId(String id) {
        return BY_ID.get(id);
    }
}
