# Blox Fruits: Ice & Flame (`bloxfruits_ie`), Minecraft 1.20.4, Forge 49.2.0

## Replace the old project
The old `src/` must be deleted first, or the old `icefruit` mod gets compiled into the jar too.

    git clone https://github.com/<you>/<repo>.git && cd <repo>
    git rm -r -q src
    # unzip this archive here (overwrite everything, including .github)
    git add -A
    git update-index --chmod=+x gradlew
    git commit -m "Rewrite: bloxfruits_ie" && git push

Actions then produces the artifact `bloxfruits-ie-mod`. Local: `./gradlew runClient`, `./gradlew build`.

## In game
* Fruits: chest loot, the "Blox Fruits" creative tab, or `/give @s bloxfruits_ie:flame_fruit`
* Z X C V F cast (rebindable). Sneak sinks in water and brakes flight/skating.
* Milk removes the fruit, keeps level/XP/Strength. `/bfruit level 300` (operator) for testing.
* Config: `config/bloxfruits_ie.toml`
