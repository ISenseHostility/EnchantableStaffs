# Changelog

The publish workflow uses the section whose heading matches `mod_version` as the release notes.

## 3.10.0

Staffs that keep their magic when you upgrade them, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### Changes
- A scroll of the spell a staff already has now raises its level in the anvil, as an enchanted book does: two of the same level make the next one, up to the spell's maximum, and otherwise the higher level counts. It costs 10 levels, like any scroll. Before, the anvil refused it.
- Magical Strengthening and Cleansing work on the item in your other hand, whichever hand holds the staff. So you can keep your sword in your main hand and the staff in your off-hand.

### Fixes
- Crafting a Reinforced Iron, Reinforced Gold or Plated Netherite Staff wiped the staff you put in: its spell, enchantments, modifier, warp point and name were gone. The new staff keeps them all now, and still comes out undamaged.

## 3.9.2

Spells that leave your mount and the neighbors alone, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### Fixes
- Your own spells hurt the animal you were riding if it is one that can't be tamed, such as a camel, pig or strider: Flame Breath set it on fire and Frost Nova froze it. Harmful spells now spare whatever you ride, and Area Heal and Healing Ray always heal it.
- Flame Breath, Freeze Breath, Dragon Breath and Healing Ray reached up to a block and a half through walls. Walls stop them now, but what sticks out above or beside a wall can still be hit.
- Gluttony ate the bowl along with the stew, and the bottle along with the honey. You get them back now, also when you sneak to feed it several at once.

## 3.9.1

Spells that work wherever you stand: indoors, in caves, in tall grass and under water. For every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### Fixes
- Ring of Fire, Ring of Fangs and Lightning Circle went off on the roof when cast indoors, and up on the surface when cast in a cave. They now go off around you, on the ground near your own height, and leave out the spots where there is none.
- Tall grass, flowers and other plants you can walk through stopped Flame Breath, Freeze Breath, Dragon Breath and Healing Ray. They also hid creatures from the spells you aim at them, such as Lightning Bolt and Entangle.
- Freeze Breath and Dragon Breath did nothing under water but still took their charge, and Healing Ray found no one to heal there. All three now work under water, and reach into it from outside. Flame Breath still doesn't: under water it now fizzles and takes no charge.

## 3.9.0

Spells that count as your own hits, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### Changes
- Your pets and your summons from Necromancy and Summon Vex go after what your spells hit, not just what you hit in melee or with an arrow. When a spell hits several creatures, monsters come before animals and villagers.
- Fireball, Draconic Fireball and Wither Skull hit creatures and walls right in front of you. Before, they started up to 2 blocks ahead, so they went past a monster next to you and through thin walls. Mind the blast: up close, it hurts you too.

### Fixes
- Monsters killed by Lightning Bolt, Lightning Circle, Flame Breath, Freeze Breath, Frost Nova or the cold of Ice Shard dropped no experience, nor the loot only players get, such as blaze rods. These kills are yours now, if the monster dies within 10 seconds of the spell.
- Fireball and Draconic Fireball flew up to a block beside your crosshair when you aimed steeply up or down.

## 3.8.0

Spells that land where you mean them to, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### Changes
- Lightning Bolt, Bite, Explosion and Turn Undead hit the creature you are aiming at. Before, they went through it to the block behind, and Lightning Bolt, Bite and Explosion fizzled when there was only sky behind it. They still go past your pets and summons, and players your team or the server protects from you.
- Cleansing also works on the armor you wear, so you can get rid of a Curse of Binding. The item in your off-hand comes first: when that has no curses, all the armor you wear is cleansed. Spectral Wings stay on until they run out.

### Fixes
- Warp could put you inside a wall if someone had built over your warp point while you were far away. It now says that the point is obstructed and takes no charge, as it already did nearby.

## 3.7.0

Summons you can rely on, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### New
- Your summons from Necromancy and Summon Vex help you fight, like tamed wolves: they go after whatever just hurt you, else after what you just hit in melee or with an arrow. That includes creatures they ignore otherwise, such as slimes. They never go after players, tamed animals or creepers.

### Changes
- Summoned undead, and those you turn with Conversion, no longer burn in the sun.
- Summoned and converted monsters can't hurt players, tamed animals or each other anymore, so a skeleton's stray arrow does no harm.
- Tamed wolves leave summoned and converted skeletons alone.

### Fixes
- Summoned and converted zombies turned on you when you hit a wild zombie near them, because it called them for help. The same went for every other monster that calls its own kind.
- A summoned or converted zombie that drowned, or a skeleton that froze, became an ordinary hostile monster. It stays on your side now, and keeps following you if you summoned it.

## 3.6.0

Scrolls you can cast, and six new Ice and Nature spells, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### New
- **Cast from scrolls**: use a scroll to cast its spell once. It takes no charge and uses up the scroll, but shares the cooldown of your staffs. A spell that fizzles doesn't use up the scroll. Warp scrolls take a warp point like a staff does. `castFromScrolls` in the `staff` config section turns this off.
- Six new spells:
  - **Frost Nova** (Ice, 150 charge): freezes and slows every creature within 6 blocks of you.
  - **Ice Shard** (Ice, 80, up to level III): hurls a fast shard of ice that hurts, slows and freezes what it hits.
  - **Ice Wall** (Ice, 120): raises a wall of ice, 5 blocks wide and 3 high, that melts after 10 seconds and leaves no water.
  - **Entangle** (Nature, 120): roots the creature you are aiming at for 5 seconds, up to 30 blocks away.
  - **Barkskin** (Nature, 300, up to level II): 20% less damage per level for 30 seconds.
  - **Harvest** (Nature, 100): harvests the ripe crops within 5 blocks and plants them again.
- Frost Nova, Ice Shard and Entangle spare your pets and summons, and players your team or the server protects from you.
- The charge bar can also show whenever your charge isn't full, or always: `visibility` in the client config.
- Datapacks can choose what Necromancy raises, with the `enchantable_staffs:necromancy_mobs` entity type tag.

### Changes
- Heal costs 50 charge instead of 100. Existing config files keep the cost they have: set `heal` to 50 yourself if you want the new one.
- Weather Alteration: sneak for clear weather.
- Summon Skeleton Horse sends the horse you summoned before away, and drops its lead and armor. Horses from before 3.6.0 always stay. `oneSkeletonHorse` in the `summons` config section turns this off.
- Casting is free in creative mode.

### Fixes
- NeoForge 1.21.1: a staff used by a machine from another mod instead of a player could crash the server.
- A Fireball or other projectile that lands after you died and respawned spares your pets too.
- Weather Alteration could pick the wrong weather when cast again right after a change, because the sky takes a moment to catch up.

## 3.5.0

Recipe viewers, safer spells and a better deal for Gluttony and Greed, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### New
- JEI, REI and EMI show what a staff can be combined with: every modifier in the smithing table, every scroll in the anvil, and a page about each spell with what it does, what it costs and how to get it. Scrolls are listed per spell, and spells the server has switched off are left out. JEI and REI pages are there on every loader the viewer is out for, except Forge on 26.1.1 and 26.1.2; EMI pages on 1.20.1 and 1.21.1.
- Spectral Wings count down their last 5 seconds above the hotbar, with a flap of wings as a warning. If they vanish while you are in the air, you get 10 seconds of Slow Falling.
- 1.20.1: the creative tab has a scroll for every spell, as on the newer versions.

### Changes
- **Gluttony** gives 5 charge per hunger point. Before, it was 1 charge per 4 hunger points, so a loaf of bread gave 2 charge; now it gives 25.
- **Greed** gives 10 times as much, and 20 times for diamonds: 10 for coal, charcoal and copper, 20 for iron and redstone, 30 for lapis, gold and emerald, 40 for amethyst and quartz, 100 for a diamond, 250 for netherite scrap and 1000 for a netherite ingot. Values from your own datapacks don't change, so you may want to raise them too.
- Area Heal and Healing Ray no longer heal monsters, or anything that is attacking you. Your pets and summons are always healed. With no one to heal, the spell isn't cast and costs nothing.

### Fixes
- Evoker Fangs, Explosion, Fireball, Draconic Fireball and Wither Skull hurt your own pets and summons, and players your team or the server protects from you. They are spared now, from the knockback too. You can still hurt yourself.
- Casting Spectral Wings again after taking the wings off, which is possible in creative, deleted the chestplate they had replaced.

## 3.4.0

Quality of life, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1.

### New
- Sneak and left-click with a Gluttony or Greed staff to feed it as many items from your off-hand as it takes to fill your charge.
- What the Greed modifier takes is data now, so modded ores and ingots can be fed too. Datapacks add files to `data/<namespace>/enchantable_staffs/greed_values/` with item ids or `#tags` and the charge each gives; the defaults are in `data/enchantable_staffs/enchantable_staffs/greed_values/vanilla.json`.
- Summons from Necromancy and Summon Vex remember who summoned them and follow that player, teleporting to catch up when they fall far behind. Each player can have 8 around them (within 128 blocks): summoning more sends the oldest away. The new `summons` config section sets the limit (0 for none) and turns following off.
- Summoned vexes fade after 30 to 120 seconds, like the ones evokers summon.
- A Warp staff's tooltip shows its warp point and dimension, or how to set one. Another player's point stays hidden.
- Staff tooltips say what the staff's modifier does.
- While Elemental Efficiency lasts, the charge HUD shows which element it makes cheaper and by how much. `showEfficientElement` in the client config turns this off.
- An `enchantable_staffs:cast_spell` advancement trigger, with optional `spell`, `element`, `cost` and `item` conditions, and four advancements that use it: Abracadabra (cast a spell), Elementalist (cast a spell of every element), Archmage (cast a spell that takes 800 charge or more) and Summoner (use Necromancy and Summon Vex).
- The mod's item tags have names, for recipe viewers.

### Changes
- Setting a warp point is free: it no longer uses charge or durability, or starts the staff cooldown. The message says where the point is.
- Gills, Critical and Elemental Efficiency can be cast again in their last 10 seconds to renew them. Before, they couldn't be cast while active at all. The message says how long until you can.
- Elemental Efficiency picks the element of the staff in your other hand, or else of the staffs in your hotbar. It is only random without either. The `efficiencyElements` config still limits which elements it can pick.
- The `greed` config section is gone, as the values are data now. Values changed there need to move to a datapack.
- Summons no longer pick up items, which they would lose when sent away.

## 3.3.0

Charge progression, for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.1. Better staffs and new staff enchantments raise the 200 charge limit, so every spell can be cast without potions.

### New
- Staffs have tiers. The best staff anywhere in your inventory raises your maximum charge (Reinforced Iron +100, Gold +100, Reinforced Gold +200, Netherite +400, Plated Netherite +500) and, from gold up, your charge regeneration (+25%, +50% for Plated Netherite). Spells cast with a gold or netherite staff cost 10% less (15% with Plated Netherite).
- Four staff enchantments, up to level III, from enchanting tables, enchanted books and librarians. They go on staffs (not scrolls) next to the spell:
  - **Capacity**: +100 maximum charge per level while the staff is in your inventory.
  - **Attunement**: charge regenerates 25% faster per level while the staff is in your inventory.
  - **Thrift**: spells cast with the staff cost 10% less per level. Tier and Thrift together take at most 50% off; Elemental Efficiency still comes on top.
  - **Reach**: spells cast with the staff reach 20% further per level. This covers aimed spells (up to 100 blocks, or 50 for Bite and Turn Undead), breaths and rays, Garden Growth, and the area of Area Heal, Glow, Conversion and Evoker Fangs.
- A Plated Netherite Staff with Capacity II, or a Netherite Staff with Capacity III, can cast every spell.
- Staff tooltips list what the staff gives while carried and when casting, and the charge cost shown is the cost with that staff.
- Staffs can be repaired in an anvil: iron ingots for iron staffs, gold ingots for gold staffs and netherite scrap for netherite staffs. The materials are in the `enchantable_staffs:repairs_iron_staffs`, `repairs_gold_staffs` and `repairs_netherite_staffs` item tags.
- The charge bar marks what the held staff's spell costs: the part a cast would use, or the charge still missing.
- A client config, `config/enchantable_staffs-client.toml`, sets where the charge HUD goes (above the hotbar, or a corner of the screen), moves it by an offset, and turns the cost mark off. Above the hotbar, it now moves up as far as extra rows of hearts need, not just one row for absorption.
- `/staffs charge get [player]`, `/staffs charge set <players> <amount>` and `/staffs charge add <players> <amount>` (permission level 2). `get` returns the charge, for `/execute store`.

### Changes
- Casting a spell that costs more than your maximum charge now points to better staffs and Capacity as well as Charge Escalation.
- The `maxCharge` and `chargeRegenPerTick` config values are now the base before staff bonuses.

## 3.2.0

Fixes and balance changes for every version: 1.20.1, 1.21.1 and 26.1 to 26.4.

Also out for **Minecraft 26.4.1** on Fabric and NeoForge, with Balm 26.4.0.3 or later (and Fabric API on Fabric). There is no Forge version for 26.4.1, for the same reason as on 26.4.

### New
- When a spell can't be cast, the action bar says why (nothing to aim at, no room, already active, a protected area, Peaceful and so on) and the spell fizzles with a sound.
- A spell that costs more than your maximum charge says so in its tooltip, and casting it tells you to raise the maximum with Charge Escalation instead of only saying you lack charge.

### Changes
- Envy only steals charge with fully charged hits, and only once every 2 seconds from the same creature, so clicking fast no longer refills the staff.
- Harmful spells spare players you can't hurt (PvP off, or a team without friendly fire), your teammates, your own pets and your friendly summons. This covers Lightning Bolt, Lightning Circle, Flame Breath, Freeze Breath, Dragon Breath, Glow and Turn Undead. Evoker Fangs go for monsters first.
- Weather Alteration only works with nothing overhead, not just anywhere in the Overworld.
- Necromancy and Summon Vex fail on Peaceful without using charge. Before, they summoned a monster that disappeared right away.

### Fixes
- Spell damage (Dragon Breath, Turn Undead, Explosion, Draconic Fireball) no longer counts as a melee hit with the staff, so it no longer triggers Envy, the Critical effect or the staff knockback setting. Getting caught in your own explosion no longer counts either.
- The `spellsBreakBlocks` config option now also covers Fireball and Wither Skull, which followed the `mobGriefing` game rule instead.
- Draconic Fireball no longer starts fires when `spellsBreakBlocks` is off.
- Explosion, Fireball, Draconic Fireball and Wither Skull no longer break blocks where the caster can't build, such as spawn protection or adventure mode.

## 3.1.0

Adds **Minecraft 26.1, 26.1.1, 26.1.2, 26.2, 26.3 and 26.4**. The 1.20.1 and 1.21.1 versions are unchanged and stay on 3.0.0.

### New
- Runs on Fabric and NeoForge for every 26.x version, and on Forge for 26.1.1 and 26.1.2. There is no Forge version for 26.1, 26.3 or 26.4, because Balm for Forge crashes at startup there, nor for 26.2, which Balm does not support on Forge. Requires Balm for the same Minecraft version (and Fabric API on Fabric) and Java 25.
- Magical Strengthening also works on spears and the mace. The weapons it accepts are in the `enchantable_staffs:strengthenable_weapons` item tag, so datapacks can change them.
- The staff and scroll models use item model definitions (`assets/enchantable_staffs/items`), so resource packs can retexture each modifier's staff.
- On 26.3 and 26.4 the charge potions are brewing recipes (`data/enchantable_staffs/recipe/brewing`), so datapacks can change them.
- On NeoForge for 26.3 and later the config file is `config/enchantable_staffs-local.toml`, following NeoForge's new config types.

## 3.0.0

A rewrite for **Minecraft 1.20.1 and 1.21.1** on **Fabric, Forge and NeoForge**, built on Balm.

### New
- Runs on Fabric and Forge for 1.20.1, and on Fabric, NeoForge and Forge for 1.21.1. Requires Balm (and Fabric API on Fabric).
- The charge HUD is a proper HUD bar with a translated label.
- On 1.21.1, spells are data-driven enchantments, so datapacks can change their weight, cost and tags.
- The server config (charge costs, disabled spells and more) is synced to every player who joins.

### Fixes
- Dedicated servers no longer crash when Warp or Wither Skull is cast.
- Players can no longer drain other players' items or charge with crafted packets.
- Cure Illness no longer crashes, and it only removes harmful effects.
- Elemental Efficiency no longer crashes after a config reload, and cheap spells are no longer free under it.
- Everyone sees their own charge on the HUD.
- Gluttony and Greed consume one item per click instead of two.
- Teleport and Warp no longer rubber-band you or leave you stuck in blocks, and Warp checks your charge first.
- Spectral Wings always give your chestplate back, even after a recast or a death.
- Magical Strengthening can no longer be found as loot or traded, and it always wears off.
- Draconic Fireball only explodes on impact, not when its chunk unloads.
- The anvil uses one scroll instead of the whole stack, and staffs with Unbreaking or Mending can take a spell.
- Spells are exclusive with each other and work with Unbreaking and Mending.
- Summons spawn with their normal equipment and stats, and Conversion leaves bosses alone.
- Charge Escalation always ends in Charge Breakdown, even when cleared with milk, and charge can no longer go over the maximum.
- Brewing: long Charge Sickness uses redstone, and the long and strong Escalation to Breakdown recipes are back.
- Create Water fizzles in the Nether; block-placing spells respect spawn protection.
- Ring of Fire only places fire where fire can go.
- Weather Alteration fails cleanly instead of spending charge when you can't see the sky.
- Breath spells hit each creature once per cast, and spell damage is credited to the caster.
- Disabled spells no longer show up in enchanting tables, loot or trades.
- Staffs lose durability and break normally.
- Spell sounds play at a normal volume.
- Gills works in waterlogged blocks and bubble columns.
- The Healing Master advancement counts spells applied with scrolls.
- Corrected tooltip numbers for Heal, Spectral Wings and Magical Strengthening.
