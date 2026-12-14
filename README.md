# Reinforced Chests (26.x port)

> **Unofficial port to Minecraft 26.4 (Fabric).**
> This is a modified version of [Reinforced Chests](https://github.com/Aton-Kish/reinforced-chests) by **Aton-Kish**,
> ported by **Samouxx** in November 2026. The original mod stopped at Minecraft 1.21.11.
> Please report problems with this port [here](https://github.com/Samouxx/reinforced-chests/issues), not to the original author.
>
> Changes from the original 4.0.0-beta:
> - ported to Minecraft 26.3 then 26.4, with its library [Reinforced Core](https://github.com/Samouxx/reinforced-core), which is bundled in the jar;
> - same block and item ids: chests from 1.21.11 worlds keep their contents (tested);
> - the automated tests (gametest) were removed;
> - requires Fabric API; Mod Menu is optional.
>
> To build: run `gradlew publishToMavenLocal` in the reinforced-core port first (same Minecraft version), then `gradlew build` here.
>
> License: MIT, like the original ([LICENSE](./LICENSE)).

The original README follows.

![Reinforced Chests](./images/header.png)

[![Mod Loader: Fabric](https://img.shields.io/static/v1?label=modloader&message=fabric&color=brightgreen)](https://www.curseforge.com/minecraft/mc-mods/fabric-api)
![Mod Environment](https://img.shields.io/static/v1?label=environment&message=client%2Fserver&color=yellow)
![Version](https://cf.way2muchnoise.eu/versions/529873.svg)
[![CurseForge](https://cf.way2muchnoise.eu/529873.svg)](https://www.curseforge.com/minecraft/mc-mods/reinforced-chests)
[![Modrinth](https://img.shields.io/modrinth/dt/FWtAXlpg?color=%2300AF5C&logo=modrinth)](https://modrinth.com/mod/reinforced-chests)
[![MIT License](https://img.shields.io/static/v1?label=licence&message=MIT&color=blue)](./LICENSE)

# Reinforced Chests

The Reinforced Chests mod adds reinforced chests.

[<img alt="Requires Fabric API" src="https://i.imgur.com/Ol1Tcf8.png" width="128"/>](https://www.curseforge.com/minecraft/mc-mods/fabric-api)

## Reinforced Storage Mod Series

- [Reinforced Shulker Boxes](https://github.com/Aton-Kish/reinforced-shulker-boxes)
- [Reinforced Barrels](https://github.com/Aton-Kish/reinforced-barrels)

## Recipe

| Name            | Type            | Ingredients                     | Recipe                                                                                               | Description                                                                                                                                                                 |
| --------------- | --------------- | ------------------------------- | ---------------------------------------------------------------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| Copper Chest    | N/A             | N/A                             | N/A                                                                                                  | A copper chest has 45 slots of inventory space, and a large copper chest has twice that amount, at 90 slots. It cannot be crafted after the Copper Age (Minecraft 1.21.9+). |
| Iron Chest      | Shaped Crafting | Any Copper Chest + Iron Ingot   | <img alt="Iron Chest Recipe" src="./images/recipes/iron_chest.png" width="256" />                    | An iron chest has 54 slots of inventory space, and a large iron chest has twice that amount, at 108 slots.                                                                  |
| Gold Chest      | Shaped Crafting | Iron Chest + Gold Ingot         | <img alt="Gold Chest Recipe" src="./images/recipes/gold_chest.png" width="256" />                    | A gold chest has 81 slots of inventory space, and a large gold chest has twice that amount, at 162 slots.                                                                   |
| Diamond Chest   | Shaped Crafting | Gold Chest + Diamond            | <img alt="Diamond Chest Recipe" src="./images/recipes/diamond_chest.png" width="256" />              | A diamond chest has 108 slots of inventory space, and a large diamond chest has twice that amount, at 216 slots.                                                            |
| Netherite Chest | Smithing        | Diamond Chest + Netherite Ingot | <img alt="Netherite Chest Recipe" src="./images/recipes/netherite_chest_smithing.png" width="256" /> | A netherite chest has 108 slots of inventory space, and a large netherite chest has twice that amount, at 216 slots. This is resistant to blast, fire and lava.             |

## Configure

[The Reinforced Core lib](https://github.com/Aton-Kish/reinforced-core) has been integrated with [Mod Menu](https://www.curseforge.com/minecraft/mc-mods/modmenu) since version 3.0.0.

![Mod Menu](./images/modmenu/modmenu.png)

### Screen Type

_Available in Reinforced Chests mod version 2.1.0+._

Screen type is `SINGLE` or `SCROLL`. (default: `SINGLE`)

| `SINGLE` screen                               | `SCROLL` screen                                |
| --------------------------------------------- | ---------------------------------------------- |
| ![Single Screen](./images/modmenu/single.png) | ![Scroll Screen](./images/modmenu/scroll6.png) |

### Scroll Screen

#### Rows

_Available in Reinforced Chests mod version 2.1.0+._

Rows is an integer in the range from `6` to `9`. (default: `6`)

| Rows: `6`                                              | Rows: `9`                                              |
| ------------------------------------------------------ | ------------------------------------------------------ |
| ![Scroll Screen: 6 rows](./images/modmenu/scroll6.png) | ![Scroll Screen: 9 rows](./images/modmenu/scroll9.png) |

## License

The Reinforced Chests mod is licensed under the MIT License, see [LICENSE](./LICENSE).
