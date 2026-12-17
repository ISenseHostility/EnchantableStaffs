# Changelog

The publish workflow uses the section whose heading matches `mod_version` as the release notes.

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
