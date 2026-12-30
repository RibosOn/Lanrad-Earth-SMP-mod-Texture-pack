# Lanrad Earth SMP mod + Texture pack

Custom **Fabric `26.4.1`** server-side mod (**`continental-weapons`**) adding **7 Continental Weapons** and **4 Secret Continental Armor pieces** for the Lanrad Earth SMP.

No client mod is required to see or use any weapon or armor piece—all items use vanilla base items with custom data components, attribute modifiers, enchantments, and server-side mechanics.

## OP Commands
- `/continental list` — Lists all item IDs.
- `/continental give <player> <item>` — Gives a weapon or armor piece to a player (tab-completable).

## 7 Weapons
Passives apply only while held in the **main hand** or **off hand**.

| ID | Name | Base Item | Durability | Key Stats & Abilities |
| --- | --- | --- | --- | --- |
| `death_scythe` | Death Scythe *(Europe)* | Netherite Sword | 5000 | `-35%` diamond sword speed, `+3` range, `+3` dmg, `5%` Bleeding (`0.5❤`/5s for 1m), `10%` Lifesteal (100% of dmg dealt), Passive **Strength I** |
| `sun_staff` | Sun Staff *(Asia)* | Iron Spear | 5000 | `+50%` speed, `+1` range, `+2` dmg, `10%` Sun Burn (1m, burns even in water), `50%` full heal on Enchanted Golden Apple, Right-click lunge `15` blocks (`10s` CD), Passive **Resistance II** |
| `ice_hammer` | Ice Hammer *(Antarctica)* | Mace | 6000 | Mace speed, `+5` full / `+3` uncharged dmg, normal mace smash disabled, `+10%` dmg per block above base jump, `5%` Freezing (instant + 1m), `5%` Root (`10s`), Passive `+125%` speed on snow & ice |
| `desert_spear` | Desert Spear *(Africa)* | Diamond Spear | 5000 | `+50%` speed, `+1` range, `+2` dmg, `5%` Hunger III (1m), `5%` fling `7` blocks up, Right-click phase through walls `5s` (`15s` CD, vanilla spear right-click disabled), Passive `+125%` speed on sand & soul sand |
| `poseidons_wrath` | Poseidon's Wrath *(Oceania)* | Trident | 5000 | Diamond sword speed, `+3` dmg, default **Riptide IV**, `5%` spawn `5` allied Drowned targeting enemy, Passive `+150%` swim speed, `+50%` speed in rain, `1.5x` dmg in water |
| `jungle_sword` | Jungle Sword *(South America)* | Netherite Sword | 5000 | `+50%` speed, `+1` range, `+2` dmg, `5%` Poison II (1m), Passive `+125%` speed in Jungle biomes & `5`-block jump height |
| `double_dagger` | Double Dagger | Netherite Sword | 5000 | `+150%` speed, `-1` range, `+2` dmg, `15%` steal `10%` of enemy health, Right-click snowball burst knockback (`2m` CD), Passive `+75%` land speed & `2x` land dmg |

## 4 Secret Armor Pieces
All pieces grant **Netherite armor & toughness values** and **`+2` Knockback Resistance**. Effects apply while worn.

| ID | Name | Base Item | Durability | Passive Effect |
| --- | --- | --- | --- | --- |
| `continental_crown` | Continental Crown | Golden Helmet | 4500 | **Fire Resistance** |
| `continental_cape` | Continental Cape | Netherite Chestplate | 5000 | **Resistance I** |
| `continental_leggings` | Continental Leggings | Netherite Leggings | 5000 | **Speed II** |
| `continental_boots` | Continental Boots | Leather Boots | 4500 | **Regeneration II** |
| `continental_wings` | Continental Wings | Elytra | 2500 | **Infinite Flight** (hold Sneak while gliding for rocketless boost; no fireworks needed) |

## Texture / Resource Pack
Included in `resourcepack/` and packaged as `Lanrad-Earth-SMP-ResourcePack.zip` on the Releases page (`pack_format` `104` for Minecraft **`26.4.1`**).
- Gives the Continental Weapons custom textures & models and **Continental Wings** custom item, broken-item, and worn-wing textures (item & broken icon textures copied from MIT-licensed [Feathery-Elytra-Wing-lytra-](https://github.com/Starzoomin/Feathery-Elytra-Wing-lytra-) `void_wings.png`, worn wing texture matched to the same palette).
- Automatically prompted when joining the server.

## Building
Requires **JDK 25**.
```bash
./gradlew build
```
The compiled JAR is generated in `build/libs/continental-weapons-1.1.0.jar`.
