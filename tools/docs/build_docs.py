#!/usr/bin/env python3
"""
Builds the three project pages from one source:

  README.md            GitHub (relative image paths)
  docs/modrinth.md     Modrinth description (absolute image URLs)
  docs/curseforge.html CurseForge description (absolute image URLs)

Spell names, levels, costs and descriptions are read from the 1.21.1 sources and
language file, so the tables always match the code. Run from anywhere:

  python3 tools/docs/build_docs.py
"""
import html
import json
import re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[2]
SRC = ROOT / "1.21.1/common/src/main"
JAVA = SRC / "java/isensehostility/enchantable_staffs"

REPO = "ISenseHostility/EnchantableStaffs"
BRANCH = "latest"  # default branch: the images must be there for Modrinth/CurseForge
RAW = f"https://raw.githubusercontent.com/{REPO}/{BRANCH}/docs/images"
GITHUB = f"https://github.com/{REPO}"
MODRINTH = "https://modrinth.com/mod/enchantable-staffs"
CURSEFORGE = "https://www.curseforge.com/minecraft/mc-mods/enchantable-staffs"
BALM_MODRINTH = "https://modrinth.com/mod/balm"
BALM_CURSEFORGE = "https://www.curseforge.com/minecraft/mc-mods/balm"
FABRIC_API_MODRINTH = "https://modrinth.com/mod/fabric-api"
FABRIC_API_CURSEFORGE = "https://www.curseforge.com/minecraft/mc-mods/fabric-api"

ELEMENT_NAMES = {
    "NATURE": "Nature", "FIRE": "Fire", "ENDER": "Ender", "WATER": "Water", "ICE": "Ice",
    "LIGHTNING": "Lightning", "PURE": "Pure", "UNDEAD": "Undead", "SUMMON": "Summon", "NONE": "-",
}
ROMAN = ["", "I", "II", "III", "IV", "V"]

# Images are shown at their native size (pills x3, buttons x2, headers x4, icons x2 of the
# pixel art) so the pixels stay sharp; scaling them by a fraction makes them blurry.


# ---------------------------------------------------------------------------- data

def load_spells():
    lang = json.loads((SRC / "resources/assets/enchantable_staffs/lang/en_us.json").read_text())
    config = (JAVA / "config/StaffConfig.java").read_text()
    costs = dict(re.findall(r"@Synced public int (\w+) = (\d+);", config))
    source = (JAVA / "spell/SpellType.java").read_text()
    spells = []
    for m in re.finditer(r'^\s+[A-Z_]+\("(\w+)", (\d+), c -> c\.(\w+), s -> s\.\w+, Spells::\w+, ([A-Z_, ]+)\)', source, re.M):
        spell_id, max_level, cost_key, elements = m.groups()
        spells.append({
            "name": lang[f"enchantment.enchantable_staffs.{spell_id}"],
            "level": ROMAN[int(max_level)],
            "cost": int(costs[cost_key]),
            "elements": " / ".join(ELEMENT_NAMES[e.strip()] for e in elements.split(",")),
            "desc": lang[f"enchantment.enchantable_staffs.{spell_id}.desc"],
        })
    if len(spells) < 30:
        raise SystemExit(f"only parsed {len(spells)} spells, SpellType.java changed?")
    return sorted(spells, key=lambda s: s["name"])


STAFFS = [
    ("Iron Staff", "80", "14", "3 iron ingots + redstone (crafting table)"),
    ("Reinforced Iron Staff", "140", "12", "Iron Staff + 3 iron ingots + an emerald"),
    ("Gold Staff", "120", "25", "Iron Staff + gold block (smithing table, no template)"),
    ("Reinforced Gold Staff", "180", "22", "Gold Staff + 3 gold ingots + a diamond"),
    ("Netherite Staff", "260", "15", "Gold Staff + netherite ingot (smithing table, no template). Fire resistant"),
    ("Plated Netherite Staff", "280", "20", "Netherite Staff ringed by 4 gold ingots and 4 gold nuggets. Fire resistant"),
]

MODIFIERS = [
    ("Cold Affinity", "Blue Ice", "Regenerate charge twice as fast in cold biomes."),
    ("Heat Affinity", "Shroomlight", "Regenerate charge twice as fast in hot biomes."),
    ("Gluttony", "Cake", "Left-click to feed it the food in your off-hand: 5 charge per hunger point (a loaf of bread gives 25)."),
    ("Greed", "Block of Emerald", "Left-click to feed it ores and gems from your off-hand (coal 10, iron 20, a diamond 100, a netherite ingot 1000)."),
    ("Envy", "Eye of Ender", "Fully charged melee hits steal charge equal to the target's maximum health, once every 2 seconds per creature."),
]

POTIONS = [
    ("Charge Escalation", "Awkward Potion + Lapis Lazuli",
     "Doubles your maximum charge (more with glowstone). When it ends, or is cleared with milk, Charge Breakdown follows."),
    ("Charge Breakdown", "Charge Escalation + Fermented Spider Eye",
     "Lowers your maximum charge."),
    ("Charge Insertion", "Awkward Potion + Ice",
     "Instantly restores 250 charge (500 with glowstone), then gives you Charge Sickness."),
    ("Charge Sickness", "Charge Insertion + Fermented Spider Eye",
     "While sick, Charge Insertion does nothing."),
]

FEATURES = [
    ("staff", "<b>6 staffs</b> from iron to plated netherite, each with its own durability and enchantability."),
    ("book", "<b>36 spells</b> as enchantments: fireballs, lightning, healing, warping, summons, spectral wings and more."),
    ("bolt", "<b>Charge magic</b>: every spell costs charge, which regenerates over time and shows on your HUD."),
    ("scroll", "<b>Scrolls</b> carry a spell and put it on any staff in an anvil for a flat 10 levels."),
    ("gem", "<b>Staff modifiers</b> from the smithing table that change how a staff gathers charge."),
    ("potion", "<b>Charge potions</b> to raise, lower and refill your charge."),
    ("gear", "<b>Server config</b> for every cost and spell, synced to every player who joins."),
    ("book", "<b>Recipe viewer support</b> for JEI, REI and EMI: staff modifiers, scrolls and a page about every spell."),
    ("star", "<b>Advancements</b> to guide you from your first staff to Staff Master."),
]

CONFIG_POINTS = [
    "Maximum charge, charge regeneration and the staff cooldown",
    "The charge cost of every spell",
    "Switch any spell off: it leaves enchanting tables, loot and trades and can no longer be cast",
    "Whether destructive spells can break blocks",
    "Charge values for the Greed modifier, and which elements Elemental Efficiency can pick",
]

# Display heights of the badges: half the size tools/art/generate.py draws them at.
# Two pills fit side by side in an ~800px column, and three buttons in a row.
PILL_HEIGHT = 30
BUTTON_HEIGHT = 63

PILL_ROWS = [
    [("minecraft", "Minecraft 1.20.1, 1.21.1 and 26.1 to 26.4.1"), ("side", "Client and server")],
    [("loaders", "Fabric, Forge, NeoForge"), ("license", "GPL-3.0")],
]

VERSIONS = [
    ("26.1 to 26.4.1", "Fabric, NeoForge (and Forge on 26.1.1 and 26.1.2)", "Balm for the same version (and Fabric API on Fabric)"),
    ("1.21.1", "Fabric, NeoForge, Forge", "Balm 21.0.63+ (and Fabric API on Fabric)"),
    ("1.20.1", "Fabric, Forge", "Balm 7.3+ (and Fabric API on Fabric)"),
]


# ---------------------------------------------------------------------------- shared text

ABOUT = ("Enchantable Staffs adds magic staffs that cast spells. Spells are enchantments: find them in the "
         "enchanting table, on enchanted books and scrolls, then cast them with right-click. Every cast costs "
         "charge, a mana pool that refills on its own, so choose your spells wisely.")

HOW_TO = [
    "Craft an <b>Iron Staff</b> and upgrade it as you progress.",
    "Enchant it at an <b>enchanting table</b>, or combine it with an enchanted book or scroll in an <b>anvil</b>.",
    "<b>Right-click</b> to cast. The spell's charge cost is shown in the tooltip; hold <b>Shift</b> for details.",
    "A staff holds <b>one spell</b>, but keeps Unbreaking and Mending alongside it.",
]

CHARGE_POINTS = [
    "You start with <b>200 charge</b> and regain <b>1 charge per tick</b> (20 per second).",
    "Your charge is shown above the hotbar while you hold a staff.",
    "After a cast, all your staffs share a short cooldown.",
    "<b>Elemental Efficiency</b> makes spells of one element 15% cheaper per level for a minute.",
]

LICENSE_TEXT = "Enchantable Staffs is licensed under the GPL-3.0."


def strip_tags(text):
    return re.sub(r"</?b>", "", text)


def md_bold(text):
    return text.replace("<b>", "**").replace("</b>", "**")


# ---------------------------------------------------------------------------- markdown

def markdown(img, platform):
    """platform: 'github' or 'modrinth'."""
    spells = load_spells()
    out = []
    a = out.append

    def header(name, alt):
        a(f'<p align="center"><img src="{img}/headers/{name}.png" alt="{alt}" width="860"></p>\n')

    def bullets(items):
        for icon, text in items:
            a(f'<img src="{img}/icons/{icon}.png" width="32" height="32" align="top" alt=""> {md_bold(text)}  ')
        a("")

    a(f'<p align="center"><img src="{img}/banner.png" alt="Enchantable Staffs"></p>\n')
    a('<p align="center">')
    for row in PILL_ROWS:
        a("  " + " ".join(f'<img src="{img}/badges/{badge}.png" alt="{alt}" height="{PILL_HEIGHT}">' for badge, alt in row) + "<br>")
    a('</p>\n')
    a('<p align="center">')
    a(f'  <a href="{BALM_MODRINTH}"><img src="{img}/badges/requires-balm.png" alt="Requires Balm" height="{BUTTON_HEIGHT}"></a>')
    a(f'  <a href="{FABRIC_API_MODRINTH}"><img src="{img}/badges/requires-fabric-api.png" alt="Requires Fabric API on Fabric" height="{BUTTON_HEIGHT}"></a>')
    a(f'  <a href="{GITHUB}"><img src="{img}/badges/source.png" alt="Source code on GitHub" height="{BUTTON_HEIGHT}"></a>')
    if platform == "github":
        a('  <br>')
        a(f'  <a href="{MODRINTH}"><img src="{img}/badges/modrinth.png" alt="Download on Modrinth" height="{BUTTON_HEIGHT}"></a>')
        a(f'  <a href="{CURSEFORGE}"><img src="{img}/badges/curseforge.png" alt="Download on CurseForge" height="{BUTTON_HEIGHT}"></a>')
    a('</p>\n')

    header("about", "About")
    a(ABOUT + "\n")
    for i, step in enumerate(HOW_TO, 1):
        a(f"{i}. {md_bold(step)}")
    a("")

    header("features", "Features")
    bullets(FEATURES)

    header("staffs", "Staffs")
    a("| Staff | Durability | Enchantability | How to get it |")
    a("|---|:---:|:---:|---|")
    for name, durability, enchantability, recipe in STAFFS:
        a(f"| **{name}** | {durability} | {enchantability} | {recipe} |")
    a("")
    bullets([("scroll", "<b>Scroll</b>: 4 paper, 4 gold ingots and a Glowing Quill. Enchant it like a book."),
             ("book", "<b>Glowing Quill</b>: a feather and a glow ink sac.")])

    header("spells", "Spells")
    a("Spells can be found in enchanting tables, on enchanted books (loot and librarians) and on scrolls. "
      "Costs are the defaults; servers can change them.\n")
    if platform == "github":
        a("<details>\n<summary><b>All 36 spells</b></summary>\n")
    a("| Spell | Max | Charge | Element | Effect |")
    a("|---|:---:|:---:|---|---|")
    for s in spells:
        a(f"| **{s['name']}** | {s['level']} | {s['cost']} | {s['elements']} | {s['desc']} |")
    if platform == "github":
        a("\n</details>")
    a("")

    header("modifiers", "Modifiers")
    a("Combine a staff with a material in a **smithing table** (no template needed) to give it a modifier. "
      "A staff has one modifier at a time; its spell, enchantments and name are kept.\n")
    a("| Modifier | Material | Effect |")
    a("|---|---|---|")
    for name, material, effect in MODIFIERS:
        a(f"| **{name}** | {material} | {effect} |")
    a("")

    header("charge", "Charge")
    bullets([("bolt", t) for t in CHARGE_POINTS])

    header("potions", "Potions")
    a("| Potion | Brewing | Effect |")
    a("|---|---|---|")
    for name, recipe, effect in POTIONS:
        a(f"| **{name}** | {recipe} | {effect} |")
    a("\nRedstone makes them last longer and glowstone makes them stronger, like vanilla potions.\n")

    header("config", "Config")
    a("The config lives in `config/enchantable_staffs-common.toml` (`config/enchantable_staffs-local.toml` on "
      "NeoForge for 26.3 and later). The server's values are sent to every player who joins, so tooltips and the "
      "HUD always match the server.\n")
    bullets([("gear", t) for t in CONFIG_POINTS])

    header("compatibility", "Compatibility")
    a("| Minecraft | Loaders | Requires |")
    a("|---|---|---|")
    for mc, loaders, requires in VERSIONS:
        a(f"| **{mc}** | {loaders} | {requires} |")
    a("\nInstall it on both the client and the server.\n")

    if platform == "github":
        header("download", "Download")
        a(f'<p align="center">\n  <a href="{MODRINTH}"><img src="{img}/badges/modrinth.png" alt="Download on Modrinth" height="{BUTTON_HEIGHT}"></a>\n'
          f'  <a href="{CURSEFORGE}"><img src="{img}/badges/curseforge.png" alt="Download on CurseForge" height="{BUTTON_HEIGHT}"></a>\n</p>\n')
        a("### Building from source\n")
        a("Each Minecraft version is its own Gradle project (Java 25 for 26.x, Java 21 for 1.21.1, Java 17 for 1.20.1). "
          "The `26.x` project builds every 26.x version from one source tree; choose one with `-Pmc`:\n")
        a("```bash\ncd 26.x\n./gradlew build -Pmc=26.4.1\n```\n")
        a("Jars end up in `<loader>/build/libs`. `./gradlew :fabric:runGametest` runs the game tests. "
          "The `1.19.2` folder holds the old 2.x Forge version for reference; it is not maintained.\n")
    a("---\n")
    a(f'<p align="center"><sub>{LICENSE_TEXT} Made by ISenseHostility.</sub></p>')
    return "\n".join(out) + "\n"


# ---------------------------------------------------------------------------- curseforge html

def curseforge(img):
    spells = load_spells()
    e = html.escape
    out = []
    a = out.append

    def center(inner):
        a(f'<p style="text-align: center;">{inner}</p>')

    def header(name, alt):
        center(f'<img src="{img}/headers/{name}.png" alt="{alt}" width="860" />')

    def table(head, rows):
        a('<table style="width: 100%; border-collapse: collapse;" border="1" cellpadding="6">')
        a("<thead><tr>" + "".join(f"<th>{h}</th>" for h in head) + "</tr></thead>")
        a("<tbody>")
        for row in rows:
            a("<tr>" + "".join(f"<td>{c}</td>" for c in row) + "</tr>")
        a("</tbody></table>")

    def bullets(items):
        a("<ul>")
        for icon, text in items:
            a(f'<li><img src="{img}/icons/{icon}.png" width="32" height="32" alt="" /> {text}</li>')
        a("</ul>")

    center(f'<img src="{img}/banner.png" alt="Enchantable Staffs" />')
    center("<br />".join(" ".join(f'<img src="{img}/badges/{b}.png" alt="{alt}" height="{PILL_HEIGHT}" />' for b, alt in row)
                         for row in PILL_ROWS))
    center(f'<a href="{BALM_CURSEFORGE}"><img src="{img}/badges/requires-balm.png" alt="Requires Balm" height="{BUTTON_HEIGHT}" /></a> '
           f'<a href="{FABRIC_API_CURSEFORGE}"><img src="{img}/badges/requires-fabric-api.png" alt="Requires Fabric API on Fabric" height="{BUTTON_HEIGHT}" /></a> '
           f'<a href="{GITHUB}"><img src="{img}/badges/source.png" alt="Source code on GitHub" height="{BUTTON_HEIGHT}" /></a>')

    header("about", "About")
    a(f"<p>{e(ABOUT)}</p>")
    a("<ol>" + "".join(f"<li>{step}</li>" for step in HOW_TO) + "</ol>")

    header("features", "Features")
    bullets(FEATURES)

    header("staffs", "Staffs")
    table(["Staff", "Durability", "Enchantability", "How to get it"],
          [[f"<b>{e(n)}</b>", d, en, e(r)] for n, d, en, r in STAFFS])
    bullets([("scroll", "<b>Scroll</b>: 4 paper, 4 gold ingots and a Glowing Quill. Enchant it like a book."),
             ("book", "<b>Glowing Quill</b>: a feather and a glow ink sac.")])

    header("spells", "Spells")
    a("<p>Spells can be found in enchanting tables, on enchanted books (loot and librarians) and on scrolls. "
      "Costs are the defaults; servers can change them.</p>")
    table(["Spell", "Max", "Charge", "Element", "Effect"],
          [[f"<b>{e(s['name'])}</b>", s["level"], str(s["cost"]), e(s["elements"]), e(s["desc"])] for s in spells])

    header("modifiers", "Modifiers")
    a("<p>Combine a staff with a material in a <b>smithing table</b> (no template needed) to give it a modifier. "
      "A staff has one modifier at a time; its spell, enchantments and name are kept.</p>")
    table(["Modifier", "Material", "Effect"], [[f"<b>{e(n)}</b>", e(m), e(x)] for n, m, x in MODIFIERS])

    header("charge", "Charge")
    bullets([("bolt", t) for t in CHARGE_POINTS])

    header("potions", "Potions")
    table(["Potion", "Brewing", "Effect"], [[f"<b>{e(n)}</b>", e(r), e(x)] for n, r, x in POTIONS])
    a("<p>Redstone makes them last longer and glowstone makes them stronger, like vanilla potions.</p>")

    header("config", "Config")
    a("<p>The config lives in <code>config/enchantable_staffs-common.toml</code> "
      "(<code>config/enchantable_staffs-local.toml</code> on NeoForge for 26.3 and later). The server's values are "
      "sent to every player who joins, so tooltips and the HUD always match the server.</p>")
    bullets([("gear", e(t)) for t in CONFIG_POINTS])

    header("compatibility", "Compatibility")
    table(["Minecraft", "Loaders", "Requires"], [[f"<b>{mc}</b>", e(l), e(r)] for mc, l, r in VERSIONS])
    a("<p>Install it on both the client and the server.</p>")
    a("<hr />")
    center(f"<small>{e(LICENSE_TEXT)} Made by ISenseHostility.</small>")
    return "\n".join(out) + "\n"


def main():
    (ROOT / "README.md").write_text(markdown("docs/images", "github"))
    (ROOT / "docs/modrinth.md").write_text(markdown(RAW, "modrinth"))
    (ROOT / "docs/curseforge.html").write_text(curseforge(RAW))
    print(f"wrote README.md, docs/modrinth.md, docs/curseforge.html ({len(load_spells())} spells)")


if __name__ == "__main__":
    main()
