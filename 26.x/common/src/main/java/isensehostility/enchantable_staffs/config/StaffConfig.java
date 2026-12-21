package isensehostility.enchantable_staffs.config;

import isensehostility.enchantable_staffs.EnchantableStaffs;
import net.blay09.mods.balm.platform.config.reflection.Comment;
import net.blay09.mods.balm.platform.config.reflection.Config;
import net.blay09.mods.balm.platform.config.reflection.NestedType;
import net.blay09.mods.balm.platform.config.reflection.Synced;

import java.util.ArrayList;
import java.util.List;

/**
 * Balm reflection config. Written to config/enchantable_staffs-common.toml (enchantable_staffs-local.toml on
 * NeoForge for 26.3 and later, where Balm registers it as a LOCAL config).
 * Values marked {@link Synced} are sent from the server to every client, so
 * tooltips always show the charge costs the server actually uses.
 */
@Config(EnchantableStaffs.MOD_ID)
public class StaffConfig {

    @Synced
    @Comment("Maximum charge a player has without staffs or charge effects. The best staff in the inventory adds to it (tier and Capacity).")
    public int maxCharge = 200;

    @Comment("Charge a player regains every tick (20 ticks = 1 second), before staff bonuses.")
    public int chargeRegenPerTick = 1;

    @Comment("Whether the charge potions (Escalation, Breakdown, Insertion, Sickness) can be brewed.")
    public boolean chargePotions = true;

    @Comment("General staff behaviour.")
    public Staff staff = new Staff();

    @Comment("Charge each spell costs to cast.")
    public ChargeCosts chargeCosts = new ChargeCosts();

    @Comment("Set a spell to false to remove it from enchanting tables, loot and trades, and stop it from being cast.")
    public Spells enabledSpells = new Spells();

    @Comment("Charge gained per item fed to a staff with the Greed modifier.")
    public Greed greed = new Greed();

    @Comment("Elements Elemental Efficiency can pick from. Valid values: nature, fire, ender, water, ice, lightning, pure, undead, summon")
    @NestedType(String.class)
    public List<String> efficiencyElements = new ArrayList<>(List.of("nature", "fire", "ender", "water", "ice", "lightning", "pure", "undead", "summon"));

    public static class Staff {
        @Comment("Knockback multiplier for melee hits with a staff (1.0 = vanilla).")
        public double knockback = 2.0;

        @Comment("Cooldown in ticks (20 ticks = 1 second) applied to every staff after a successful cast.")
        public int cooldown = 30;

        @Comment("Whether destructive spells (Explosion, Fireball, Draconic Fireball, Wither Skull) can break blocks and start fires. They never do where the caster may not build, such as spawn protection or adventure mode.")
        public boolean spellsBreakBlocks = true;
    }

    public static class ChargeCosts {
        @Comment("Charge cost of Teleport.")
        @Synced public int teleport = 200;
        @Comment("Charge cost of Create Water.")
        @Synced public int createWater = 60;
        @Comment("Charge cost of Create Lava.")
        @Synced public int createLava = 80;
        @Comment("Charge cost of Lightning Bolt.")
        @Synced public int lightningBolt = 100;
        @Comment("Charge cost of Fireball.")
        @Synced public int fireball = 100;
        @Comment("Charge cost of Draconic Fireball.")
        @Synced public int draconicFireball = 120;
        @Comment("Charge cost of Dragon Breath.")
        @Synced public int dragonBreath = 110;
        @Comment("Charge cost of Flame Breath.")
        @Synced public int flameBreath = 90;
        @Comment("Charge cost of Freeze Breath.")
        @Synced public int freezeBreath = 90;
        @Comment("Charge cost of Area Heal.")
        @Synced public int areaHeal = 300;
        @Comment("Charge cost of Cleansing.")
        @Synced public int cleansing = 400;
        @Comment("Charge cost of Critical.")
        @Synced public int critical = 900;
        @Comment("Charge cost of Cure Illness.")
        @Synced public int cureIllness = 300;
        @Comment("Charge cost of Explosion.")
        @Synced public int explosion = 120;
        @Comment("Charge cost of Weather Alteration.")
        @Synced public int weatherAlteration = 100;
        @Comment("Charge cost of Lightning Circle.")
        @Synced public int lightningCircle = 200;
        @Comment("Charge cost of Ring of Fire.")
        @Synced public int ringOfFire = 150;
        @Comment("Charge cost of Heal.")
        @Synced public int heal = 100;
        @Comment("Charge cost of Greater Heal.")
        @Synced public int greaterHeal = 100;
        @Comment("Charge cost of Glow.")
        @Synced public int glow = 80;
        @Comment("Charge cost of Turn Undead.")
        @Synced public int turnUndead = 120;
        @Comment("Charge cost of Gills.")
        @Synced public int gills = 600;
        @Comment("Charge cost of Warp.")
        @Synced public int warp = 300;
        @Comment("Charge cost of Summon Skeleton Horse.")
        @Synced public int summonSkeletonHorse = 80;
        @Comment("Charge cost of Necromancy.")
        @Synced public int necromancy = 100;
        @Comment("Charge cost of Magical Strengthening.")
        @Synced public int magicalStrengthening = 900;
        @Comment("Charge cost of Spectral Wings.")
        @Synced public int spectralWings = 1000;
        @Comment("Charge cost of Elemental Efficiency.")
        @Synced public int elementalEfficiency = 900;
        @Comment("Charge cost of Wither Skull.")
        @Synced public int witherSkull = 150;
        @Comment("Charge cost of Healing Ray.")
        @Synced public int healingRay = 120;
        @Comment("Charge cost of Garden Growth.")
        @Synced public int gardenGrowth = 60;
        @Comment("Charge cost of Bite.")
        @Synced public int bite = 100;
        @Comment("Charge cost of Ring of Fangs.")
        @Synced public int ringOfFangs = 200;
        @Comment("Charge cost of Summon Vex.")
        @Synced public int summonVex = 200;
        @Comment("Charge cost of Evoker Fangs.")
        @Synced public int evokerFangs = 200;
        @Comment("Charge cost of Conversion.")
        @Synced public int conversion = 300;
    }

    public static class Spells {
        @Comment("Whether Teleport can be obtained and cast.")
        @Synced public boolean teleport = true;
        @Comment("Whether Create Water can be obtained and cast.")
        @Synced public boolean createWater = true;
        @Comment("Whether Create Lava can be obtained and cast.")
        @Synced public boolean createLava = true;
        @Comment("Whether Lightning Bolt can be obtained and cast.")
        @Synced public boolean lightningBolt = true;
        @Comment("Whether Fireball can be obtained and cast.")
        @Synced public boolean fireball = true;
        @Comment("Whether Draconic Fireball can be obtained and cast.")
        @Synced public boolean draconicFireball = true;
        @Comment("Whether Dragon Breath can be obtained and cast.")
        @Synced public boolean dragonBreath = true;
        @Comment("Whether Flame Breath can be obtained and cast.")
        @Synced public boolean flameBreath = true;
        @Comment("Whether Freeze Breath can be obtained and cast.")
        @Synced public boolean freezeBreath = true;
        @Comment("Whether Area Heal can be obtained and cast.")
        @Synced public boolean areaHeal = true;
        @Comment("Whether Cleansing can be obtained and cast.")
        @Synced public boolean cleansing = true;
        @Comment("Whether Critical can be obtained and cast.")
        @Synced public boolean critical = true;
        @Comment("Whether Cure Illness can be obtained and cast.")
        @Synced public boolean cureIllness = true;
        @Comment("Whether Explosion can be obtained and cast.")
        @Synced public boolean explosion = true;
        @Comment("Whether Weather Alteration can be obtained and cast.")
        @Synced public boolean weatherAlteration = true;
        @Comment("Whether Lightning Circle can be obtained and cast.")
        @Synced public boolean lightningCircle = true;
        @Comment("Whether Ring of Fire can be obtained and cast.")
        @Synced public boolean ringOfFire = true;
        @Comment("Whether Heal can be obtained and cast.")
        @Synced public boolean heal = true;
        @Comment("Whether Greater Heal can be obtained and cast.")
        @Synced public boolean greaterHeal = true;
        @Comment("Whether Glow can be obtained and cast.")
        @Synced public boolean glow = true;
        @Comment("Whether Turn Undead can be obtained and cast.")
        @Synced public boolean turnUndead = true;
        @Comment("Whether Gills can be obtained and cast.")
        @Synced public boolean gills = true;
        @Comment("Whether Warp can be obtained and cast.")
        @Synced public boolean warp = true;
        @Comment("Whether Summon Skeleton Horse can be obtained and cast.")
        @Synced public boolean summonSkeletonHorse = true;
        @Comment("Whether Necromancy can be obtained and cast.")
        @Synced public boolean necromancy = true;
        @Comment("Whether Magical Strengthening can be obtained and cast.")
        @Synced public boolean magicalStrengthening = true;
        @Comment("Whether Spectral Wings can be obtained and cast.")
        @Synced public boolean spectralWings = true;
        @Comment("Whether Elemental Efficiency can be obtained and cast.")
        @Synced public boolean elementalEfficiency = true;
        @Comment("Whether Wither Skull can be obtained and cast.")
        @Synced public boolean witherSkull = true;
        @Comment("Whether Healing Ray can be obtained and cast.")
        @Synced public boolean healingRay = true;
        @Comment("Whether Garden Growth can be obtained and cast.")
        @Synced public boolean gardenGrowth = true;
        @Comment("Whether Bite can be obtained and cast.")
        @Synced public boolean bite = true;
        @Comment("Whether Ring of Fangs can be obtained and cast.")
        @Synced public boolean ringOfFangs = true;
        @Comment("Whether Summon Vex can be obtained and cast.")
        @Synced public boolean summonVex = true;
        @Comment("Whether Evoker Fangs can be obtained and cast.")
        @Synced public boolean evokerFangs = true;
        @Comment("Whether Conversion can be obtained and cast.")
        @Synced public boolean conversion = true;
    }

    public static class Greed {
        @Comment("Charge gained from coal or charcoal.")
        public int coal = 1;
        @Comment("Charge gained from a copper ingot.")
        public int copper = 1;
        @Comment("Charge gained from an iron ingot.")
        public int iron = 2;
        @Comment("Charge gained from redstone dust.")
        public int redstone = 2;
        @Comment("Charge gained from lapis lazuli.")
        public int lapis = 3;
        @Comment("Charge gained from a gold ingot.")
        public int gold = 3;
        @Comment("Charge gained from an emerald.")
        public int emerald = 3;
        @Comment("Charge gained from an amethyst shard.")
        public int amethyst = 4;
        @Comment("Charge gained from nether quartz.")
        public int quartz = 4;
        @Comment("Charge gained from a diamond.")
        public int diamond = 5;
        @Comment("Charge gained from netherite scrap.")
        public int netheriteScrap = 25;
        @Comment("Charge gained from a netherite ingot.")
        public int netherite = 100;
    }
}
