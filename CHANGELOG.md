# Changelog

## 3.1.14

- Use player-owned Folia scheduling for menus, autosell, item refreshes and Bedrock callbacks. Keep the Bukkit scheduler on conventional servers.
- Preserve items from open sale and pricing menus across an orderly Folia shutdown.
- Folia requires VaultUnlocked and a Folia-compatible economy provider. Packet-based worth lore and hot reload are unavailable on Folia; menu totals still work.
- Remove the unused hard dependency on NBTAPI.

## 3.1.13 - 2026-11-26

### Added
- Added optional Floodgate 2 and Geyser API integration with native Bedrock Sell/Cancel confirmation forms. Place items in `/sell`, then close the chest to confirm on mobile.
- Added configurable Bedrock instructions, inventory title, form text, and a 60-second confirmation timeout.
- Cancelled, expired, disconnected, or failed confirmations return held items. Opening another inventory or disabling SellGUI also returns pending items.
- Form responses run on the server thread, ignore stale or duplicate replies, and recheck permissions and changing price quotes.

### Fixed
- Allow control buttons to handle collect-to-cursor clicks while keeping ordinary item collection blocked.
- Preserve the transaction logging, captured sale prices, payout failure handling, and event fixes from 3.1.12.

### Verification
- `mvn -B verify`: 48 tests passed, 0 failures, 0 errors, 0 skipped.
- Added Bedrock sale lifecycle tests, Geyser/Floodgate API and native form response tests, and a separate JVM startup/sale check without optional integration classes.
- Real mobile-client and live-server testing remain pending.

## 3.1.12 - 2026-11-08

### Fixed
- Fixed recursive event handler lookup causing a stack overflow after sales and preventing addon callbacks (issue #49).
- Added missing autosell transaction records, including item details, quantity, paid price, player, and timestamp (issue #48).
- Unified transaction logging for GUI sales, `/sellall`, and autosell. Either logging switch can disable records, and each stack is written on a separate line.
- Log entries and addon callbacks now use the same captured prices as the economy payout, including dynamic prices.
- Failed economy payouts keep the items and do not generate successful sale events, addon callbacks, or transaction records.
- Autosell now dispatches the sold event and notifies price providers after successful transactions.

### Verification
- `mvn -B -o verify`: 29 tests passed, 0 failures, 0 errors, 0 skipped.
- Covered event dispatch, GUI confirmation, autosell logging, both logging switches, dynamic price snapshots, and rejected payout retries.
- MockBukkit uses the existing Paper 1.21.11 API target. Live Minecraft 26.2 and third-party ShopGUI+/DynaShop runtime verification are still pending.

## 3.1.11 - 2026-11-03

### Fixed
- Fixed `%total%` remaining unresolved in item worth lore instead of displaying the total sell price of the stack (issue #47).
- Fixed generated worth lore accumulating when stacks are split, merged, or refreshed. Original item lore is preserved.
- Kept `%price%` compatible with the existing unit-price display and `/u` suffix. `%amount%` can be used to display stack size.

### Verification
- Added MockBukkit and JUnit tests to the normal Maven build.
- `mvn -B -o verify`: 10 tests passed, 0 failures, 0 errors, 0 skipped.
- Verified main plugin startup/shutdown, stack totals, unit-price compatibility, lore cleanup, and decimal-comma formatting.
- MockBukkit targets the existing Paper 1.21.11 API; live-server verification on Minecraft 26.2 is still pending.

## 3.1.9 - 2026-08-13

### Added
- Added built-in and PlaceholderAPI placeholder support for sell-menu, autosell, price-evaluation, and price-setter GUI titles.

### Verified
- `mvn -q -DskipTests package`
- Built main plugin and both addon jars.

## 3.1 - 2026-06-06

### Added
- Added external SellGUI price provider API for addon plugins.
- Added `SellGUI-DynaShop` addon support for ShopGUIPlus-DynaShop dynamic sell prices.
- Added `plugins/SellGUI/addons/` addon loading so SellGUI can load addon jars from its own data folder.

### Fixed
- Fixed sound lookup on Youer/Paper-NeoForge hybrid servers by avoiding direct `Sound.valueOf` calls.

### Verified
- `mvn -q -DskipTests package`
- Built jar: `target/SellGUI-3.1.jar`

## 3.0.5 - 2026-05-14

### Changed
- Updated plugin and Maven version to `3.0.5`.
- Worth lore packet display now respects the configured `prices.calculation-method` instead of forcing extra Essentials or ShopGUI+ fallbacks after the main price lookup.
- Worth lore packet lines are now sent with `italic: false` so tooltip formatting stays clean.

### Fixed
- Fixed worth lore still appearing for MMOItems or Nexo items without a SellGUI price when `prices.calculation-method: "config"` was intended to suppress that fallback.
- Fixed worth lore lines being rendered italic in packet-based tooltip display.
- Fixed synthetic Nexo slot refresh after inventory clicks, which could interfere with Nexo 1.21.2+ component-based attribute tooltip display.

### Verified
- `mvn -q -DskipTests package`
- Built jar: `target/SellGUI-3.0.5.jar`

## 3.0.4 - 2026-05-13

### Changed
- Updated plugin and Maven version to `3.0.4`.
- Stack normalization now skips Nexo items so SellGUI does not rewrite custom Nexo metadata during normalization passes.

### Fixed
- Fixed Nexo items being normalized through Bukkit item meta during stack cleanup events such as join, quit, smelt result cleanup, and plugin shutdown cleanup.

### Verified
- `mvn -q -DskipTests package`
- Built jar: `target/SellGUI-3.0.4.jar`

## 3.0.3 - 2026-05-13

### Changed
- Updated plugin and Maven version to `3.0.3`.
- Worth lore packet handling now updates only the packet lore component instead of rebuilding Bukkit item meta.

### Fixed
- Fixed Nexo custom attribute displays resetting to default/vanilla formatting when worth lore was shown.

### Verified
- `mvn -q -DskipTests package`
- Built jar: `target/SellGUI-3.0.3.jar`

## 3.0.2 - 2026-05-11

### Added
- Added `item-model`, `hide-tool-tip`, and `tooltip-style` support for `custommenuitems.yml` entries.
- Added example comments for modern item component fields in `custommenuitems.yml`.

### Changed
- Updated plugin and Maven version to `3.0.2`.

### Verified
- `git diff --check`
- `mvn -q -DskipTests package`
- Built jar: `target/SellGUI-3.0.2.jar`

## 3.0.1 - 2026-05-10

### Added
- Added `menus:` support documentation and examples in `custommenuitems.yml` so custom menu buttons can be limited to specific sell menus.
- Added `worth-lore-whitelist-gui` and `worth-lore-whitelist-gui-titles` to `config.yml`.
- Added worth-lore GUI title normalization for plain titles, legacy hex colors, and MiniMessage-style hex color tags.

### Changed
- Updated plugin and Maven version to `3.0.1`.
- Worth lore can now run in blacklist mode as before, or whitelist mode when `worth-lore-whitelist-gui` is enabled.
- Price evaluation now stores an explicit `evaluated` marker alongside `current_price`.
- Stacking normalization now preserves evaluated item lore and `current_price` instead of treating them as temporary data.

### Fixed
- Fixed sell button lore replacing lines such as `Click to review the total.` and causing duplicate `Total Value` lines.
- Fixed evaluated/random-price items losing their evaluated lore during stacking normalization.
- Fixed evaluated/random-price items losing sellability when `current_price` was removed during normalization.
- Fixed evaluated item detection so `current_price` is recognized as an evaluated state.

### Verified
- `mvn -q -DskipTests package`
- Built jar: `target/SellGUI-3.0.1.jar`

## 3.0.0 - 2026-05-09

### Added
- Added multi-menu sell GUI support through separate files in `gui/sell_menus/`.
- Added default sell menu: `gui/sell_menus/default.yml`.
- Added fishing-only sell menu example: `gui/sell_menus/fishing.yml`.
- Added `/sellgui <menu>` support so players can open a specific sell menu.
- Added `/sellgui <player> <menu>` support for opening a specific menu for another player.
- Added tab completion for available sell menu IDs.
- Added exclusive menu item rules so configured items can only be sold in their assigned menu.
- Added item stack normalization after furnace smelting, furnace extraction, player join, player quit, and plugin disable.
- Added `stacking` config section to control item stack normalization behavior.
- Added bundled `libs/shopgui-api-3.1.0.jar` so Maven builds work after cloning the repository.

### Changed
- Reworked SellGUI core logic around `SellMenuConfig` for cleaner multi-menu handling.
- Split the old root `gui.yml` into a `gui/` folder:
  - `gui/sell_menus/default.yml`
  - `gui/sell_menus/fishing.yml`
  - `gui/price_setter.yml`
  - `gui/price_evaluation.yml`
  - `gui/autosell_settings.yml`
- Updated config loading to merge all GUI YAML files from the `gui/` folder at runtime.
- Cleaned `config.yml` so core settings stay separate from GUI layout settings.
- Updated plugin version to `3.0.0`.
- Updated Maven configuration to use the bundled ShopGUI API jar.
- Updated sell GUI rendering and confirm flow to respect the active menu.
- Updated autosell settings GUI to fit the cleaned config structure.

### Fixed
- Fixed `/sellall` selling items that should be locked to an exclusive sell menu.
- Fixed autosell selling items that should be locked to an exclusive sell menu.
- Fixed intermittent item stacking problems caused by temporary SellGUI evaluation metadata and lore.
- Fixed evaluated item metadata causing vanilla items to stay split after smelting, join/leave, or server restart.
- Fixed GUI config generation so new installs create the new `gui/` folder structure instead of a root `gui.yml`.
- Fixed build portability by committing the ShopGUI API dependency used by `pom.xml`.

### Migration Notes
- `src/main/resources/gui.yml` has been removed.
- Server configs should now use the generated `plugins/SellGUI/gui/` folder.
- Each sell menu should live in its own YAML file under `plugins/SellGUI/gui/sell_menus/`.
- Items configured as exclusive to one menu will be skipped by other sell menus, `/sellall`, and autosell.

### Verified
- `git diff --check`
- `mvn -q -DskipTests package`
- Built jar: `target/SellGUI-3.0.0.jar`
