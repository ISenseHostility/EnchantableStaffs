package isensehostility.enchantable_staffs.spell;

import isensehostility.enchantable_staffs.config.ModConfig;
import isensehostility.enchantable_staffs.config.StaffConfig;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.function.Function;
import java.util.function.Predicate;

import static isensehostility.enchantable_staffs.spell.Element.*;

/**
 * Every spell the mod adds, with its enchanting properties, elements, config hooks and behaviour.
 * The registry path of the matching enchantment is {@link #getId()}.
 */
public enum SpellType {
    TELEPORT("teleport", Enchantment.Rarity.VERY_RARE, 1, 10, c -> c.teleport, s -> s.teleport, Spells::teleport, ENDER),
    CREATE_WATER("create_water", Enchantment.Rarity.COMMON, 1, 10, c -> c.createWater, s -> s.createWater, Spells::createWater, WATER),
    CREATE_LAVA("create_lava", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.createLava, s -> s.createLava, Spells::createLava, FIRE),
    LIGHTNING_BOLT("lightning_bolt", Enchantment.Rarity.COMMON, 1, 10, c -> c.lightningBolt, s -> s.lightningBolt, Spells::lightningBolt, LIGHTNING),
    FIREBALL("fireball", Enchantment.Rarity.COMMON, 2, 10, c -> c.fireball, s -> s.fireball, Spells::fireball, FIRE),
    DRACONIC_FIREBALL("draconic_fireball", Enchantment.Rarity.UNCOMMON, 2, 10, c -> c.draconicFireball, s -> s.draconicFireball, Spells::draconicFireball, FIRE, ENDER),
    FLAME_BREATH("flame_breath", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.flameBreath, s -> s.flameBreath, Spells::flameBreath, FIRE),
    FREEZE_BREATH("freeze_breath", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.freezeBreath, s -> s.freezeBreath, Spells::freezeBreath, ICE),
    DRAGON_BREATH("dragon_breath", Enchantment.Rarity.RARE, 1, 10, c -> c.dragonBreath, s -> s.dragonBreath, Spells::dragonBreath, ENDER),
    AREA_HEAL("area_heal", Enchantment.Rarity.RARE, 1, 10, c -> c.areaHeal, s -> s.areaHeal, Spells::areaHeal, PURE),
    CLEANSING("cleansing", Enchantment.Rarity.VERY_RARE, 1, 10, c -> c.cleansing, s -> s.cleansing, Spells::cleansing, PURE),
    EXPLOSION("explosion", Enchantment.Rarity.COMMON, 5, 20, c -> c.explosion, s -> s.explosion, Spells::explosion, NONE) {
        @Override
        public String getSpecialTooltip() {
            return "tooltip.enchantable_staffs.special.explosion";
        }

        @Override
        public ChatFormatting getSpecialTooltipColor() {
            return ChatFormatting.RED;
        }
    },
    CURE_ILLNESS("cure_illness", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.cureIllness, s -> s.cureIllness, Spells::cureIllness, PURE),
    CRITICAL("critical", Enchantment.Rarity.VERY_RARE, 4, 10, c -> c.critical, s -> s.critical, Spells::critical, NONE),
    WEATHER_ALTERATION("weather_alteration", Enchantment.Rarity.COMMON, 1, 10, c -> c.weatherAlteration, s -> s.weatherAlteration, Spells::weatherAlteration, WATER, LIGHTNING, FIRE) {
        @Override
        public String getSpecialTooltip() {
            return "tooltip.enchantable_staffs.special.weather_alteration";
        }

        @Override
        public ChatFormatting getSpecialTooltipColor() {
            return ChatFormatting.GOLD;
        }
    },
    LIGHTNING_CIRCLE("lightning_circle", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.lightningCircle, s -> s.lightningCircle, Spells::lightningCircle, LIGHTNING),
    RING_OF_FIRE("ring_of_fire", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.ringOfFire, s -> s.ringOfFire, Spells::ringOfFire, FIRE),
    HEAL("heal", Enchantment.Rarity.COMMON, 2, 10, c -> c.heal, s -> s.heal, Spells::heal, PURE),
    GREATER_HEAL("greater_heal", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.greaterHeal, s -> s.greaterHeal, Spells::greaterHeal, PURE),
    GLOW("glow", Enchantment.Rarity.COMMON, 1, 10, c -> c.glow, s -> s.glow, Spells::glow, PURE),
    TURN_UNDEAD("turn_undead", Enchantment.Rarity.UNCOMMON, 3, 10, c -> c.turnUndead, s -> s.turnUndead, Spells::turnUndead, PURE),
    GILLS("gills", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.gills, s -> s.gills, Spells::gills, WATER),
    WARP("warp", Enchantment.Rarity.VERY_RARE, 1, 10, c -> c.warp, s -> s.warp, Spells::warp, ENDER),
    SUMMON_SKELETON_HORSE("summon_skeleton_horse", Enchantment.Rarity.COMMON, 1, 10, c -> c.summonSkeletonHorse, s -> s.summonSkeletonHorse, Spells::summonSkeletonHorse, SUMMON, UNDEAD),
    NECROMANCY("necromancy", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.necromancy, s -> s.necromancy, Spells::necromancy, UNDEAD),
    MAGICAL_STRENGTHENING("magical_strengthening_staff", Enchantment.Rarity.RARE, 4, 10, c -> c.magicalStrengthening, s -> s.magicalStrengthening, Spells::magicalStrengthening, NONE),
    SPECTRAL_WINGS("spectral_wings", Enchantment.Rarity.VERY_RARE, 1, 10, c -> c.spectralWings, s -> s.spectralWings, Spells::spectralWings, ENDER),
    ELEMENTAL_EFFICIENCY("elemental_efficiency", Enchantment.Rarity.RARE, 2, 10, c -> c.elementalEfficiency, s -> s.elementalEfficiency, Spells::elementalEfficiency, NONE),
    WITHER_SKULL("wither_skull", Enchantment.Rarity.RARE, 1, 10, c -> c.witherSkull, s -> s.witherSkull, Spells::witherSkull, UNDEAD),
    HEALING_RAY("healing_ray", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.healingRay, s -> s.healingRay, Spells::healingRay, PURE),
    GARDEN_GROWTH("garden_growth", Enchantment.Rarity.COMMON, 1, 10, c -> c.gardenGrowth, s -> s.gardenGrowth, Spells::gardenGrowth, NATURE),
    BITE("bite", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.bite, s -> s.bite, Spells::bite, SUMMON),
    RING_OF_FANGS("ring_of_fangs", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.ringOfFangs, s -> s.ringOfFangs, Spells::ringOfFangs, SUMMON),
    SUMMON_VEX("summon_vex", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.summonVex, s -> s.summonVex, Spells::summonVex, SUMMON),
    EVOKER_FANGS("evoker_fangs", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.evokerFangs, s -> s.evokerFangs, Spells::evokerFangs, SUMMON),
    CONVERSION("conversion", Enchantment.Rarity.RARE, 1, 10, c -> c.conversion, s -> s.conversion, Spells::conversion, UNDEAD),
    FROST_NOVA("frost_nova", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.frostNova, s -> s.frostNova, Spells::frostNova, ICE),
    ICE_SHARD("ice_shard", Enchantment.Rarity.COMMON, 3, 10, c -> c.iceShard, s -> s.iceShard, Spells::iceShard, ICE),
    ICE_WALL("ice_wall", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.iceWall, s -> s.iceWall, Spells::iceWall, ICE),
    ENTANGLE("entangle", Enchantment.Rarity.UNCOMMON, 1, 10, c -> c.entangle, s -> s.entangle, Spells::entangle, NATURE),
    BARKSKIN("barkskin", Enchantment.Rarity.RARE, 2, 10, c -> c.barkskin, s -> s.barkskin, Spells::barkskin, NATURE),
    HARVEST("harvest", Enchantment.Rarity.COMMON, 1, 10, c -> c.harvest, s -> s.harvest, Spells::harvest, NATURE);

    private final String id;
    private final Enchantment.Rarity rarity;
    private final int maxLevel;
    private final int costPerLevel;
    private final Function<StaffConfig.ChargeCosts, Integer> chargeCost;
    private final Predicate<StaffConfig.Spells> enabled;
    private final Spell spell;
    private final Element[] elements;

    SpellType(String id, Enchantment.Rarity rarity, int maxLevel, int costPerLevel,
              Function<StaffConfig.ChargeCosts, Integer> chargeCost, Predicate<StaffConfig.Spells> enabled,
              Spell spell, Element... elements) {
        this.id = id;
        this.rarity = rarity;
        this.maxLevel = maxLevel;
        this.costPerLevel = costPerLevel;
        this.chargeCost = chargeCost;
        this.enabled = enabled;
        this.spell = spell;
        this.elements = elements;
    }

    public String getId() {
        return id;
    }

    public Enchantment.Rarity getRarity() {
        return rarity;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    /** Minimum enchanting power for a level, identical to the 1.19.2 values. */
    public int getMinCost(int level) {
        return 10 + costPerLevel * (level - 1);
    }

    public int getMaxCost(int level) {
        return maxLevel == 1 ? 50 : getMinCost(level) + 50;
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
}
