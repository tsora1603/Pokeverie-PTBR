# Pokéverie Third-Party Licenses

Last updated November 29, 2026.

This notice covers third-party files that the production CurseForge export bundles outside its managed downloads, including components embedded in Pokéverie Core. Paths below are relative to the installed instance unless they identify an entry inside a JAR or ZIP.

## Pokéverie Core

### Integrated code and assets

| Component | Location inside the Core JAR | License and credits |
| --- | --- | --- |
| Cobblemon Intros | `META-INF/licenses/cobblemon-intros.txt` | MIT. NeoForge port of bravely_beep's [Cobblemon Intros](https://github.com/bravely-beep/cobblemon_intros). |
| Cobblemon Black & White Battle Music | `META-INF/licenses/blackwhite-battle-music.txt` | MIT. Battle music and species additions by calliestinks. [Project](https://modrinth.com/datapack/blackwhite-battle-music). |
| Legendary Monuments CN (传说遗迹汉化补丁) | `META-INF/licenses/lmcn.txt` | All Rights Reserved (ARR). 下次一定能出货 authorized the inclusion of the integrated translations. |
| 炽白专用骑乘添加以及修复 | `packs/ride_fix_data/` and `packs/ride_fix_resource/` | ARR. 下次一定能出货 authorized inclusion of the original riding patches and modifications. |
| 阿尔宙斯特效包整合 | `packs/custom_arceus_legendary/LICENSE.txt` | ARR. Pack by 烛守 for 方可梦：炽白真形. See the embedded notice for the scope. |

### Jar-in-Jar mods and libraries

| File under `META-INF/jarjar/` | License and credits |
| --- | --- |
| `Cobbreeding-neoforge-2.4.1.jar` | MIT. Fuzuki and ludichat31. [Source](https://gitlab.com/ludichat/Cobbreeding). |
| `VirtualLoot-neoforge-0.4.1.jar` | MIT. LunazStudios. See the nested JAR’s `LICENSE.txt`. |
| `XaeroClaims-1.3.0.jar` | ARR. 下次一定能出货 authorized inclusion. |
| `charta-neoforge-1.21.1-1.3.0.jar` | MPL-2.0. D4rkness_King and P1nero. Includes commonmark-java 0.24.0 under BSD-2-Clause. [commonmark-java source](https://github.com/commonmark/commonmark-java/tree/commonmark-parent-0.24.0). |
| `cobbleeffortvr-neoforge-1.0.jar` | ARR. XiaoCaoAwA authorized inclusion in Pokéverie. |
| `cobblemonnpcarcquestcompat-1.2.1.jar` | MPL-2.0 per JAR metadata. P1nero. |
| `extra-move-anims-cobblemon-1.7v1.0.2.jar` | MIT. Instrafe. [Source](https://gitlab.com/instrafe/more-move-anims). |
| `fsweep_stackfix-1.0.0.jar` | MIT per JAR metadata. FSweep Extract-First Stack Fix. |
| `hoverboards_pocket-1.0.jar` | ARR. 下次一定能出货 authorized inclusion. |
| `matthiesen-lib-api-neoforge-1.12.0.jar` | MIT. Adam Matthiesen. [Source](https://github.com/Matthiesen-dev/matthiesen-lib). |
| `matthiesen-lib-neoforge-1.12.0.jar` | MIT. Adam Matthiesen. [Source](https://github.com/Matthiesen-dev/matthiesen-lib). |
| `msd_special_move_fix-1.0.0.jar` | MIT per JAR metadata. SOLO. |
| `rbrctai-neoforge-1.21.1-0.16.2-beta.jar` | AGPL-3.0-or-later per the upstream release. Surilexa. [Release](https://modrinth.com/mod/cobblemon-recobbled-advanced-trainer-ai/version/0.16.2-beta) · [Source](https://github.com/Surilexa/Cobblemon-RunAndBunAPI). |

The Run & Bun AI release JAR matches the Modrinth SHA-512. Its internal NeoForge metadata still says MIT and reports 0.16.1-beta. The entry above follows the upstream release page and uses the published archive name. The Core build adds an automatic module name when nesting the JAR.

## Standalone mods

| File | License and credits                                                                                                                                                                                                                                                                          |
| --- |----------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------|
| `mods/cobblesafari-neoforge-1.21.1-0.4.1.jar` | CC-BY-NC-SA-4.0. Maxigregrze. [Project](https://modrinth.com/mod/cobblesafari) · [Source](https://github.com/maxigregrze/CobbleSafari) · [Approved Non-CurseForge Mods](https://docs.google.com/spreadsheets/d/176Wv-PZUo9hFxy6oC6N8tWdquBLPRtSuLbNK-r0_byM/edit?gid=23949688#gid=23949688). |

## Global resource packs

| File under `global_packs/resourcepacks/` | License and credits |
| --- | --- |
| `berrypouch-interface.zip` | MIT. den1s64. Pack metadata credits VinnyStalck and JoallBlue130. [Project](https://modrinth.com/resourcepack/cobblemon-interface-berry-pouch). |
| `EeveelutionsReimagined.zip` | CC-BY-NC-4.0. SK4N. See `LICENSE.txt` in the ZIP. [Project](https://modrinth.com/resourcepack/eeveelutions-reimagined). |
| `PokeverieSoundtrack.zip` | Pokestir authorized use of the arrangements in Pokéverie and Cobblemon Rumble with attribution. Track credits, source links, and the permission screenshot are in the ZIP. [Artist](https://pokestir.com/). |
| `Zygarde Model and Effects.zip` | ARR. Author-authorized for Pokéverie. [Author](https://space.bilibili.com/23342266). |
| `Iron Valiant Model and Effects.zip` | ARR. Author-authorized for Pokéverie. [Author](https://space.bilibili.com/23342266). |
| `[K] RCT Trainers+ [1.6] v2.1.zip` | Author-authorized for Pokéverie. Local edit of phoenixforest’s RCT Trainers+ v2.1. [Upstream project](https://www.curseforge.com/minecraft/texture-packs/rct-trainer-textures-plus). |
| `[L] Custom RCT Route NPCs.zip` | Author-authorized for Pokéverie. See `Disclaimer and Credits.txt` in the ZIP for the individual skin creators. |

## Global data packs and combined packs

| File | License and credits |
| --- | --- |
| `global_packs/both/MissingMon_v3.6.1 [Floral Awakening ]-fix.zip` | Local fixed variant of MissingMons by RedRiibon. Redistribution terms for this variant are unverified. [Upstream project](https://www.curseforge.com/minecraft/data-packs/official-missingmons-cobblemon). |
| `global_packs/both/StylesUponStyles.v.1.5.zip` | CC-BY-NC-SA-4.0 per [Modrinth](https://modrinth.com/datapack/styles-upon-styles). See the packaged README for credits. |
| `global_packs/both/Ultimate Unleashed.zip` | ARR. Author-authorized for Pokéverie. [Author](https://space.bilibili.com/23342266). |
| `global_packs/datapacks/Cobblemon Sniffer Archaeology v1.1.zip` | MIT. Instrafe. [Project](https://modrinth.com/mod/cobblemon-sniffer-archaeology). |
| `global_packs/datapacks/CobblemonRaidDenDesigns-0.5_RELEASE.zip` | CC-BY-NC-ND-4.0. TertiXOfficial. [Project](https://modrinth.com/datapack/cobblemonraiddens-typedesigns). |
| `global_packs/datapacks/MythicalExploration1.1.zip` | MPL-2.0. oreocrimson. [Project](https://modrinth.com/mod/cobblemon-mythical-exploration). |

## Required DLC payloads

| File under `config/dlc_manager/required/` | License and credits |
| --- | --- |
| `cobblemon-additions-4.3.0.jar` | ARR per [Modrinth](https://modrinth.com/datapack/cobblemon-additions/version/4.3.0). |

## Rights and attribution

Rights in third-party works remain with their respective authors and maintainers. For entries marked unverified, the project link identifies the upstream publisher and the file path identifies the copy audited here.
