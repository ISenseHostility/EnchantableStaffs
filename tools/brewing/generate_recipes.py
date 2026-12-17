#!/usr/bin/env python3
"""Writes the charge potion brewing recipes for Minecraft 26.3 and later, where brewing recipes are data.

Older versions add the same mixes in code (26.x/common/src/brewing_mixes/.../ModBrewing.java): keep the
two lists in step. Like vanilla, every mix is written for the potion, splash potion and lingering potion,
and every charge potion can be turned into its splash (gunpowder) and lingering (dragon's breath) form.

    python3 tools/brewing/generate_recipes.py [output folder]

The output folder defaults to 26.x/common/src/brewing_recipes/resources/data/enchantable_staffs/recipe/brewing.
Old files there are removed first.
"""
import json
import os
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.dirname(os.path.abspath(__file__))))
OUT = os.path.join(ROOT, "26.x", "common", "src", "brewing_recipes", "resources",
                   "data", "enchantable_staffs", "recipe", "brewing")

MOD = "enchantable_staffs"

# (input potion, reagent, output potion); ids without a namespace are this mod's.
MIXES = [
    ("minecraft:awkward", "lapis_lazuli", "charge_escalation"),
    ("charge_escalation", "redstone", "charge_escalation_long"),
    ("charge_escalation", "glowstone_dust", "charge_escalation_strong_1"),
    ("charge_escalation_strong_1", "glowstone_dust", "charge_escalation_strong_2"),
    ("charge_escalation_strong_2", "glowstone_dust", "charge_escalation_strong_3"),

    ("charge_escalation", "fermented_spider_eye", "charge_breakdown"),
    ("charge_escalation_long", "fermented_spider_eye", "charge_breakdown_long"),
    ("charge_escalation_strong_1", "fermented_spider_eye", "charge_breakdown_strong_1"),
    ("charge_escalation_strong_2", "fermented_spider_eye", "charge_breakdown_strong_2"),
    ("charge_escalation_strong_3", "fermented_spider_eye", "charge_breakdown_strong_3"),
    ("charge_breakdown", "redstone", "charge_breakdown_long"),
    ("charge_breakdown", "glowstone_dust", "charge_breakdown_strong_1"),
    ("charge_breakdown_strong_1", "glowstone_dust", "charge_breakdown_strong_2"),
    ("charge_breakdown_strong_2", "glowstone_dust", "charge_breakdown_strong_3"),

    ("minecraft:awkward", "ice", "charge_insertion"),
    ("charge_insertion", "glowstone_dust", "charge_insertion_strong"),

    ("charge_insertion", "fermented_spider_eye", "charge_sickness"),
    ("charge_sickness", "redstone", "charge_sickness_long"),
]

CONTAINERS = ["potion", "splash_potion", "lingering_potion"]

# (container, reagent, new container), as in vanilla.
TRANSFORMATIONS = [
    ("potion", "gunpowder", "splash_potion"),
    ("splash_potion", "dragon_breath", "lingering_potion"),
]


def full(potion_id):
    return potion_id if ":" in potion_id else f"{MOD}:{potion_id}"


def path(potion_id):
    return potion_id.split(":")[-1]


def recipe(container, potion, reagent, output_container, output_potion):
    return {
        "type": "minecraft:brewing",
        "input": {
            "item": f"minecraft:{container}",
            "potion_contents": {"potions": full(potion)},
        },
        "output": {
            "components": {"minecraft:potion_contents": {"potion": full(output_potion)}},
            "id": f"minecraft:{output_container}",
        },
        "reagent": {"item": f"minecraft:{reagent}"},
    }


def main():
    out = sys.argv[1] if len(sys.argv) > 1 else OUT
    shutil.rmtree(out, ignore_errors=True)
    os.makedirs(out)
    recipes = {}
    potions = []
    for potion, reagent, result in MIXES:
        for container in CONTAINERS:
            recipes[f"{container}_{path(potion)}_{reagent}"] = recipe(container, potion, reagent, container, result)
        for p in (potion, result):
            if ":" not in p and p not in potions:
                potions.append(p)
    for container, reagent, output_container in TRANSFORMATIONS:
        for potion in potions:
            recipes[f"{container}_{potion}_{reagent}"] = recipe(container, potion, reagent, output_container, potion)
    for name, data in sorted(recipes.items()):
        with open(os.path.join(out, name + ".json"), "w") as f:
            json.dump(data, f, indent=2)
            f.write("\n")
    print(f"wrote {len(recipes)} brewing recipes to {os.path.relpath(out, ROOT)}")


if __name__ == "__main__":
    main()
