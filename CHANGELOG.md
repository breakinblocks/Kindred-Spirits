# Changelog

## 1.1.0

- New players start with a Kindred Charm. Use it to preview the available companions and choose one to join you, tamed and bonded.
- The starter gallery and charm screens use rendering and animation code adapted from BBLib for rounded Astral glass panels, buttons, and animated transitions. Enable `reduce_interface_motion` in the client config to skip selection and hover animations.
- Added the `start_with_kindred` config option and a datapack starter roster. All companions except the T-Rex and Baby Dragon are available by default.

- Added Maud'Dib, a desert mouse you can tame with wheat seeds near dead bushes at sunset. Choose its Saltpan or Red Mesa skin in the charm.
- Maud'Dib warns you of nearby hostiles with Sand Listener, fights with Heel Kick, and slows attackers with Dust Veil.
- At level 10, visit Maud'Dib on Stay for a 50% chance at an archaeology gift, once per Minecraft day across all your scouts.
- At level 15, Water Finder points out exposed water and fills the Dewcatcher Wrap. The wrap stores up to 10 charges and spends one per empowered Dust Veil.
- At level 30, mark camp with a compass and activate Homeward Beat to burrow home together within the same dimension.

## 1.0.10

- Updated to Minecraft 26.4. Requires NeoForge 26.4.0.25-beta and GeckoLib 5.6-alpha-1 or newer.
- Added two skins each for the Nightfox (Ember, Moonlit), T-Rex (Jungle, Magma), Baby Dragon (Crimson, Frost), Quokka (Ash, Caramel) and Gremlin (Patched, Swamp), and a Timber skin for the Direwolf. Pick one with the Skin button in the charm screen.

## 1.0.9

- Fixed mod interaction edgecase possible dupes
- Added an optional baby body for the Mini Player: full-size head on a half-size body. Switch it with the Adult / Baby button beside the skin box in the charm screen (breakinblocks/Kindred-Spirits#13). `/kindredspirits minime` takes an optional `adult` or `baby` at the end.

## 1.0.8

- Added the Companion Bed. Hurt companions rest in a nearby bed and heal with Regeneration II. Dye the cushion any color.
- Tamed companions on Stay now use their abilities without being bonded. Right-click one with an empty hand to toggle its abilities.
- A bonded T-Rex or Direwolf can be ridden: press Mount in its pack. Hold sprint to gallop.
- Night Ward now gives 30 seconds of Fire Resistance, and the Nightfox wards itself when it takes fire damage.
- Companion attack and armor grow faster with level, and each star adds 5% attack and 0.25 armor.
- Meteor Call and the Battery shock now scale with attack.
- Bond xp bonus raised to 2.5x at bond 30 (was 1.5x), and each star adds 20% xp.
- Fixed the bond xp bonus not applying to most xp orbs.
- Added `/kindredspirits minime [mc_name] ["custom name"]` to summon an unbonded Mini Player that wanders on its own. Operators only by default (`minime_permission_level`).
- New config options: `star_attack_bonus`, `star_armour_bonus`, `star_experience_bonus` and `bond_experience_bonus`. Existing configs keep their old `attack_per_level` and `armour_per_level` until updated or deleted.

## 1.0.7

- Companions level about 50% faster. Existing configs keep their old `base_experience` until updated or deleted.
- Releasing a resting or dead companion now brings it out beside you instead of deleting it.
- Added `/kindredspirits skin <player>` to dress your Mini Player in a player's skin.

## 1.0.6

- Raised every companion's level 1 health by 2.5 times: Baby Dragon and Gremlin 25, Nightfox 35, Mini Player, Quokka and Direwolf 45, T-Rex 75. These are the defaults in `kindredspirits-startup.toml`, so an existing config file keeps its old values until it is updated or deleted.

## 1.0.5

- Fixed the Kindred Charm losing track of a companion after its owner teleported away, which grayed out every button with no way to call, rest or release it. The charm now records where the companion is whenever it changes chunk or its chunk unloads.
- If the charm still cannot find a companion that is out, Call to me re-forms it beside you from what the charm remembers, and Release bond works too. The lost copy is removed if its chunk ever loads again, so its gear cannot be duplicated. Players already stuck this way can press Call to me after updating.
- The charm screen shows "Out of reach" instead of "Resting in the charm" for a companion it cannot find.

## 1.0.4

- Fixed companions leveling from xp returned by graves or xp storage blocks.
- Advancement and command xp no longer level companions.

## 1.0.3

- Fixed the Mini Player's Helping Hand duplicating items through reversible recipes, such as unpacking an iron block into ingots and packing them back (breakinblocks/Kindred-Spirits#10). Helping Hand now skips any craft whose result can be turned back into one of its ingredients within a few recipe steps, counting every recipe type, not only crafting.
- Added `helping_hand_recipe_blacklist` to the common config, a list of crafting recipe ids Helping Hand never copies. An entry ending in `*` matches by prefix, so `somemod:*` covers a whole mod.
- Added `helping_hand_reverse_depth` to the common config (default 4), how many recipe steps that check follows.

## 1.0.2

- Glowing parts of the Baby Dragon, Gremlin, Nightfox and T-Rex no longer flicker when using Iris with a shader pack.

## 1.0.1

Minor internal refactor

## 1.0.0

Initial Mod release
