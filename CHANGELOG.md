# Changelog

## 1.0.10 (pre-release)

- **Fixed the garbled slots, buttons and bars on the bottom screen** (issue 9). TL Pro runs its own copy of the game data; since the
  Google Play update of December 2026 the sprite sheets are laid out differently there, and the app cut its sprites from the wrong copy.
  The sprites are now decoded from the data TL Pro really runs. Found and fixed by @bbrink68 (pull request 10).
- The app remembers which game data the sprites came from. When an update of TL Pro or the game changes it, the setup screen opens and
  asks to prepare the sprites again instead of showing broken pictures. *Prepare again* now also refreshes a companion that is already
  open, and an interrupted preparation no longer counts as finished.
- **Colours like in the game.** The sky is the game's own sky texture multiplied with the game's live sky colour, and the scenery is
  lit the same way (with the grey haze of rain), so it follows the time of day, weather and biome of the top screen. The dark film
  over the picture is much weaker. Compared with the game side by side in rain and storm; night, sunset, blood moon and other biomes
  use the same live colour but have not been compared yet - reports are welcome.
- Tinted items and creatures (gel, slimes ...) use the game's own colour formula.
- The mod pack is version 12: import it again (*Send the mod to TL Pro*) and restart the game. With the older pack the colours are worked out from the
  time of day only.

## 1.0.9 (pre-release)

- **All-in-one installer, no PC needed.** The app opens a setup screen: it checks that Terraria and TL Pro are installed, decodes the game's
  sprites, fonts and backgrounds from your own installed Terraria on the device (a UnityFS reader written for the purpose; the output is
  pixel-identical to the Python tools' and takes seconds), hands the mod pack that travels inside the app to TL Pro (TL Pro asks to
  import / replace the pack) and shows live whether the mod answers in the running game. When all is in place the icon opens the companion
  directly; *Setup* stays reachable from the language menu. The PC installer and tools remain as an alternative.

## 1.0.8 (pre-release)

- Release tooling: `tools/release.py` keeps manifest, TL Pro pack version and CHANGELOG in step (the pack version had stayed at 9
  since 1.0.5, so TL Pro could treat newer packs as the same version - the next pack is version 11) and can publish; `--check` verifies.
- The app tells you when the mod running in the game is older than the app needs ("import the new pack and restart the game").
- Mod messages are shown in the app's language (EN / ES / PL tables for all of them); a command that got no answer now says so instead of
  failing silently; a persistent hint appears when the game sprites are missing; the language picker shows the app version, mod
  protocol and number of sprite pages for bug reports; accents keyboard (Spanish / Polish) in chat.
- The diagnostic mod operations are off unless `DEBUG` is set in `main.js` (smaller loopback surface); `SECURITY.md` explains the model.
- Tests: `node tests/mod_load.mjs` (mod against a mock runtime) and `python tests/test_strings.py`; both run in CI.
- Long-press on an item shows a game-style mini tooltip (rarity-coloured name, stats, the game's own lines, reforge changes) while held;
  releasing it is not a tap. Town NPCs without a head icon (Old Man) show their sprite in the People list.
- Search in the Craft recipes list (filtered on the mod side, protocol 3) and in the bestiary (known names only).
- NPC conversation window rebuilt: portrait, name and role, the NPC's words scaled to fit, and the real buttons of the conversation (Shop, Help, Craft, Heal, Happiness, Quest, Close ...) taken from the game's own list; the Guide's Craft button opens the recipe lookup, which also has item search. Mod protocol 4.
- With "Hide HUD" on, the game's own conversation, shop, Guide crafting, housing, banner, emote and bestiary windows and the page icons are no longer drawn on the top screen (the companion shows them); empty locked equipment slots no longer print two labels over each other.
- Fixed wrong colours of small atlas pages (512 px and smaller: NPC head icons such as the Guide's, many buff icons such as the pumpkin / candles, map and minimap icons): the palette is now chosen by block count. The installer now redoes the sprite step by itself when the device holds an older decoding (marker file `atlas-version.txt`).
- Inventory search (keyboard panel; non-matching items dim) and map markers for world spawn, bed and last death point.
- Housekeeping: old sprite cache folders are deleted, the stage-1 tester (`MainActivity`, `GridView`, `TlProPanel`,
  `TerrariaMapView`) and the native-bridge build step are gone, the cleartext-traffic flag is removed, guides / description /
  architecture notes describe the current features.

## 1.0.7 (installer, pre-release)

- One-step installer: `Install.bat` (Windows) / `python3 tools/install.py` finds or downloads adb, installs the signed app, copies the
  TL Pro mod pack to the device and decodes the sprites from your own installed Terraria. Released as
  `Terraduo-Companion-<version>-installer.zip` next to the plain APK. No code changes in the app itself.

## 1.0.6 (quality of life, pre-release)

- Chat: the game's chat log and an on-screen keyboard (English / Russian, shift, slash commands) - the companion window is not
  focusable, so there is no system keyboard. Opened with the new bubble button in the top bar.
- Emotes: the game's emote bubbles as a panel (all 151, four pages); a tap shows the bubble over your character.
- Buffs: tapping a pet buff sends the pet away (the same as the game's pet button); a long press ends any other buff. The buff name
  and time no longer flash and vanish. Equipment has Pet / Light switches to call them back.
- Equipment: the game's eye buttons on accessory slots (hide how an accessory looks), plus the same for helmet / body / legs and a
  Wings switch (drawn only; defence, set bonuses and flight are untouched).
- Smoother scenery: background layers fade in and the old scene fades out when the biome changes.
- Bigger buttons everywhere (top bar, filters, shop, equipment, people, chat, recipes, map) and a re-laid-out People list.
- Fixes: the chat Send key was squeezed to zero width; sprite requests longer than 1 KB were refused by the mod.
- Bestiary (People tab): the game's bestiary as a grid with habitat-coloured backdrops, kill counts, silhouettes for creatures not met
  yet, filters (all / enemies / bosses / critters / town / found, and a habitat switch) and a detail page with stats, flavour text,
  habitats and drops - each part unlocked by the same rules as in the game. Swipe scrolls the grid.
- Pause button next to the chat button (freezes the game; released automatically if the companion stops polling).
- Long-press on the map names the block under the finger (only for explored tiles).
- Info accessory readings (depth meter, speedometer, ...) bottom right opposite the buffs, with a button for the full live list with icons.
- Hotbar selection drawn like the game: golden plate and an enlarged slot.
- Nearby tab: when a town NPC is close, a **Nearby** tab slides in with Talk (starts the conversation, and so the shop) and, for the
  Guide, a shortcut to the recipe lookup.
- The UI atlas extractor now colors single-palette pages without an alpha plane (the emote sheet, ...).
- Craft tab has three sub-tabs: **Recipes**, **Banners** (claim the banners you earned, one or all) and **Guide**.
- Guide recipe lookup: pick any item (or press **Recipes** in the item window) to see every recipe that makes it and every recipe
  that uses it, with ingredients and stations - handy while talking to the Guide.
- Inventory category chips (All / Weapons / Tools / Armor / Potions / Blocks) dim everything else in the grid.
- "Stack to chests" button: quick stack into nearby chests from the inventory.
- Haptic feedback on taps, drags and actions.
- Buttons, filter chips and craft sub-tabs got icons: game sprites where a fitting one exists, small drawn symbols (banner, magnifier,
  house, star, arrows) otherwise.

## 1.0.5

- New People tab: team (colour) and PvP toggle, town NPCs with a housed / homeless status, other players.
- Housing: each town NPC has "Check room" (the game's own room check at your position, drawn on the main screen, with the
  result and what is missing on the People tab) and "Move in".
- Fixed: a tap sound could swallow the command that followed it (armor sets, team, PvP, sort); actions now wait in a short
  queue.
- Equipment tab shows your total defense and the three armour sets (equipment loadouts) with one-tap switching.

## 1.0.4

- The player marker on the map now follows the player continuously: cheap state requests move it between the (slower) map
  samples, so it no longer jumps only after a zoom.
- Dragging an item to the bottom uses it: the use zone is one big area along the whole bottom (status line and hotbar included)
  instead of a strip with a dead stretch in the middle. Drinking a potion consumes only the dragged potion, not every potion
  in the bag.
- The trash keeps only the newest item: putting something in replaces what was there instead of swapping it back.
- After a chest or shop closes with Hide HUD on, the game's inventory no longer pops up on the top screen.
- The live map accepts completed samples while zooming, panning or following the player.
- Recover a trashed item into a slot or drag it directly to an applicable action zone.
- Chest and NPC shop tabs slide into view when opened. With Hide HUD on, the mirrored inventory page is hidden on top.
- Buy and sell through the game's shop routines. Equipment readouts use the game's info accessory display.
- Added Spanish and Polish, game sprites on buttons and tabs, and the game's classic or fancy heart and mana art.
- Backgrounds use the game's active biome texture tables. The extractor includes the full background and Underworld atlases.

## 1.0.3

- The explored map is kept for good: samples are merged into per-world chunks on disk, so the map is no longer rebuilt from
  scratch when you pan, zoom or restart the app or the game.
- Hotbar frame follows the item in hand again (it only keeps the stable slot while the game holds a temporary override).

## 1.0.2

- Larger item icons: slots up to 100 px with 6 px gaps, sprites fill more of each slot.
- Compact top bar (about 40 px less height) and slimmer tabs; more room for the item grid, map and craft list.
- Refreshed screenshots.

## 1.0.1

- Fixed: with the HUD hidden, the controller's Y button no longer opens the game's own inventory; it cycles the companion's
  tabs. The game's page UI owns the open state, so the inventory is closed through `GUIPageIcons.Close`.
- Fixed: a mod file regression that made every state request fail (`readChest is not defined`) in the first 1.0.0 upload.
- Plain dirt / stone caves now use the texture pair the game itself uses for the current underground style.
- Town NPC heads and boss icons (with health) on the map, the game's interface sounds, boss / NPC data in the mod.
- Build script is portable (`JAVA_HOME`, `ANDROID_SDK_ROOT`).

Not verified on a device yet: chest window, interface sounds, boss icons on the map. Cave textures for biomes other than
plain dirt are a best guess.

## 1.0.0 — first public release

- Companion app for dual-screen Android devices: inventory (drag, swap, stack, split, trash slot, sort), item window with
  context actions and reforge percentages, equipment, crafting, chests and banks, hotbar, health / mana bars with hearts /
  stars flip, buffs and info accessories, map with NPC heads and boss icons, English / Russian.
- Edge gestures while dragging: drop, use / equip / summon, trash, favourite.
- Hide HUD with controller support: L1 / R1 hotbar, Y cycles tabs.
- Backgrounds decoded from the user's own game: biome parallax layers, cave walls, day / night tint, weather, lightning flashes,
  damage / heal / mana flashes; game interface sounds.
- TL Pro mod pack (JavaScript) that exposes the game state and runs the game's own routines.
- PC tools to decode sprites, fonts and backgrounds locally from the installed game.

Known gaps: NPC dialogue / shop actions, player head on the map, exact underground backgrounds, top-screen cleanup of every
controller hint.
