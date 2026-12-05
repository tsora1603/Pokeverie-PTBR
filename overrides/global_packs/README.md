# Pokeverie Global Packs

**Source and license snapshot:** 2026-12-01 20:59 UTC. This inventory covers the 25 ZIP files in this directory on that date. Each entry records the license observed during the audit, with a release link where available. A later change to a project page should be recorded separately. See the credit and license files inside each archive and the [Pokeverie third-party notices](../Pok%C3%A9verie%20-%20Third-Party%20Licenses.md) for other components.

## Installation through CurseForge

When players import Pokeverie through the CurseForge app, CurseForge-hosted releases listed in `manifest.json` are downloaded automatically. Pokeverie uses the manifest for these upstream downloads. During a clean export, verify that each downloaded global pack is installed in the directory listed below. Local patches and other authorized files are installed through the export's `overrides/` directory. A CurseForge project link identifies the upstream release. The corresponding `projectID` and `fileID` in the manifest trigger the automatic download. See the [CurseForge export format](https://support.curseforge.com/support/solutions/articles/9000197908-exporting-a-modpack-for-curseforge-project-submission).

The audited Pokeverie 1.0.0 export duplicated several managed downloads under `overrides/global_packs/`. **Manifest** below means the exact upstream file is already listed for download. **Manifest entry pending** means the CurseForge file is currently supplied only through the old override and still needs a manifest entry for managed import. Where a row describes a local patch, the manifest downloads the named upstream file separately.

[Cobblemon Cafe 5.0](https://modrinth.com/datapack/cobble-caf-forms/version/SM2gUSAQ) by rinkablu1 is All Rights Reserved. The DLC loader downloads the author's ZIP directly from Modrinth on first launch and installs it as `both/cobble-caf-forms-5.0.0.zip`.

## `both/` — client resources and server data

| Local archive | Source, license, and installation |
| --- | --- |
| `CCCwLegends1.8.4.zip` | Xcavalier's [Complete Cobblemon Collection w Legendary Spawns 1.8.4](https://www.curseforge.com/minecraft/texture-packs/complete-cobblemon-collection-w-legendary-spawns/files/9503863). All Rights Reserved (ARR). The bundled `LICENSE` requires written permission to redistribute or bundle the archive. See `Credits.txt` and `permissions/` for the pack's contributors and upstream permissions. **Manifest entry pending** (`1293892 / 9503863`). |
| `Cobblemon-Biome-Expanded-Spawns-6.4.3.zip` | LevelsFR's Cobblemon Biome Expanded Spawns 6.4.3, ARR on both platforms. The local archive matches the [CurseForge release](https://www.curseforge.com/minecraft/data-packs/cobblemon-expanded-spawns/files/9876293) by SHA-1 and the [Modrinth release](https://modrinth.com/datapack/cobblemon-expanded-spawns/version/tyNgRUS3) by SHA-512. **Manifest entry pending** (`1333295 / 9876293`). |
| `CobblemonMoreCosmetics Release v1.1.1-1.21.x.zip` | Archaeus's [CobblemonMoreCosmetics 1.1.1](https://www.curseforge.com/minecraft/data-packs/cobblemonmorecosmetics/files/7609364). MIT per CurseForge. **Manifest**. |
| `MissingMon_v3.6.1 [Floral Awakening ]-fix.zip` | Local edit of RedRiibon's [MissingMons 3.6.1](https://www.curseforge.com/minecraft/data-packs/official-missingmons-cobblemon/files/7561731). Upstream is ARR and listed in the manifest. The edited ZIP is an override. Redistribution permission for the edited archive remains unverified. |
| `PathToLegends-1.1.1-release.zip` | beibeihuli's [Cobblemon: Path to Legends 1.1.1](https://www.curseforge.com/minecraft/data-packs/cobblemon-path-to-legends/files/7253016). CurseForge lists “Creative Commons 4.0”. The specific variant could not be verified. **Manifest**. |
| `Poké Costume 3.1.1 [Overtime!].zip` | RedRiibon's [Poké Costume 3.1.1](https://www.curseforge.com/minecraft/data-packs/poke-costume-cobblemon/files/7050635). ARR. **Manifest**. |
| `StylesUponStyles.v.1.5.zip` | [Styles Upon Styles 1.5](https://modrinth.com/datapack/styles-upon-styles/version/GmEDUt5z). Modrinth lists [CC BY-NC-SA 4.0](https://creativecommons.org/licenses/by-nc-sa/4.0/). The author also requests permission for use in packs or servers and lists additional conditions on the project page. See `README.txt` for artist credits. Override. |
| `cobble_cats.zip` | Raspix's [CobbleCats](https://www.curseforge.com/minecraft/texture-packs/cobble-cats/files/6141005). MIT per CurseForge. **Manifest**. |
| `cobblemon_letsgo_partners 1.1.zip` | Nanakusan's [Cobblemon: Let's Go! Partners 1.1](https://www.curseforge.com/minecraft/data-packs/cobblemon-lets-go-partners/files/8518503). GPLv3 per CurseForge. **Manifest**. |
| `Ultimate Unleashed.zip` | Ultimate Unleashed pack by [浣熊](https://space.bilibili.com/23342266). ARR. The Pokeverie permission record identifies it as authorized for this modpack. Override. |

## `datapacks/` — server data

| Local archive | Source, license, and installation |
| --- | --- |
| `BotanyPots - Cobblemon Integrations.zip` | Franchino961's [BotanyPots - Cobblemon Integrations](https://www.curseforge.com/minecraft/data-packs/botanypots-cobblemon-integrations/files/7714806). MIT per CurseForge and the bundled `LICENSE`. **Manifest**. |
| `Cobblemon Champions Addition [v2.1.0]-ZA.zip` | Wippee (Yippeeee on Modrinth), [Cobblemon Champions Addition v2.1.0-ZA](https://modrinth.com/datapack/cobblemon-champions-addition/version/3RZheaQB). [CC BY-SA 4.0](https://creativecommons.org/licenses/by-sa/4.0/). Override. |
| `Cobblemon Sniffer Archaeology v1.1.zip` | Instrafe's [Sniffer Archaeology (Cobblemon) 1.1](https://modrinth.com/mod/cobblemon-sniffer-archaeology/version/iWZzu42y). MIT per Modrinth. The author credits tmetcalfe89's Sniffer addon as inspiration. Override. |
| `CobblemonRaidDenDesigns-0.5_RELEASE.zip` | TertiXOfficial's [Cobblemon Raid Dens Addon - Raid Den Designs 0.5](https://modrinth.com/datapack/cobblemonraiddens-typedesigns/version/PzkSoc8f). [CC BY-NC-ND 4.0](https://creativecommons.org/licenses/by-nc-nd/4.0/). The override archive matches the upstream release. |
| `GenerousDrops-LegendaryMonuments.zip` | Belt_Buckle's [Cobblemon Generous Drops edition for Legendary Monuments](https://www.curseforge.com/minecraft/data-packs/cobblemon-generous-drops/files/8520550). MIT per CurseForge. The local archive matches the published compatibility edition. **Manifest**. |
| `MythicalExploration1.1.zip` | oreocrimson's [Cobblemon: Mythical Exploration 1.1](https://modrinth.com/mod/cobblemon-mythical-exploration/version/3qeLegK7). [MPL 2.0](https://www.mozilla.org/MPL/2.0/) per Modrinth. Override. |
| `cobblemon_letsgo_partners_1.1_movefix.zip` | Pokeverie's local partner Pikachu and Eevee move-list correction. The upstream [Let's Go! Partners 1.1](https://www.curseforge.com/minecraft/data-packs/cobblemon-lets-go-partners/files/8518503) lists GPLv3 and is downloaded through the manifest. See the patch's `README.txt` for its changes. Override. |

## `resourcepacks/` — client resources

| Local archive | Source, license, and installation |
| --- | --- |
| `Aeos Dunkers Resourcepack 1.7.zip` | Dogtorbloo's [Aeos Dunkers Skin Collection client resource pack](https://www.curseforge.com/minecraft/data-packs/aeos-dunkers-skin-collection/files/8451198). ARR. The local archive matches the published client file. **Manifest entry pending** (`1613808 / 8451198`). |
| `EeveelutionsReimagined.zip` | SK4N's [Eeveelutions Reimagined 1.3](https://modrinth.com/resourcepack/eeveelutions-reimagined/version/1IKSorXZ). [CC BY-NC 4.0](https://creativecommons.org/licenses/by-nc/4.0/) per Modrinth and the bundled `LICENSE.txt`. Override. |
| `PokeverieSoundtrack.zip` | [Pokestir](https://pokestir.com/) authorized use of the arrangements in Pokeverie and Cobblemon Rumble with attribution. Track credits, source links, and the permission screenshot are in the archive. Override. |
| `Zygarde Model and Effects.zip` | Model by D德Jun_斯 and effects by [浣熊](https://space.bilibili.com/23342266). ARR. The Pokeverie permission record identifies it as authorized for this modpack. Override. |
| `[K] RCT Trainers+ [1.6] v2.1.zip` | Local edit of phoenixforest's [Radical Cobblemon Trainer Textures Plus](https://www.curseforge.com/minecraft/texture-packs/rct-trainer-textures-plus) v2.1. The upstream project lists LGPLv3. The Pokeverie permission record identifies the edit as authorized. The manifest downloads [upstream v2.2](https://www.curseforge.com/minecraft/texture-packs/rct-trainer-textures-plus/files/8642626) separately. The edited ZIP is an override. |
| `[L] Custom RCT Route NPCs.zip` | NPC skins for custom trainer routes. The Pokeverie permission record identifies the collection as authorized. See the bundled `Disclaimer and Credits.txt` for individual artists. Individual skin terms were not independently verified. Override. |
| `berrypouch-interface.zip` | Local adaptation of den1s64's [Cobblemon Interface [Berry Pouch] 1.0](https://modrinth.com/resourcepack/cobblemon-interface-berry-pouch/version/3sIA5lLq), which Modrinth lists as MIT. The local archive has different interface assets and credits VinnyStalck and JoallBlue130 in `pack.mcmeta`. The terms for the additional assets were not independently verified. Override. |
| `Iron Valiant Model and Effects.zip` | Model by D德Jun_斯 and effects by [浣熊](https://space.bilibili.com/23342266). ARR. The Pokeverie permission record identifies it as authorized for this modpack. Override. |
