# Changelog

All notable changes to **mini-Launcher** are documented in this file.

## [v0.0.43-beta] - 2026-12-03
- Added Minimal Mode (clean, text-only labels on Home, Dock, and App Drawer with accessible touch targets).
- Added granular Layout Margins & Spacing controls with per-section reset across Home Screen, Folders, and App Drawer.
- Added Traditional vs. Large Home folders, larger open-folder typography, and unified overlay blur/transparency with translucent fallback.
- Added Work Profile display mode (Dedicated Work Tab vs. Work Folder) and folder management in Vertical/Horizontal App Drawer layouts.
- Added App Cloning (capped at 5 instances), expanded two-finger & app-launch gestures, and Smooth Launcher Handover (`.zip`, `.db`, `.xml` import with layout preview and widget placeholder frames).
- Added full local Backup & Restore (`.json` / `.zip` with schema versioning), quick layout switcher, in-app Update Changelog viewer, and aligned Dock drop slot previews.
- Removed the random wallpaper generator feature.
- Hardened manifest defaults, release R8/ProGuard rules, and repository `.gitignore` hygiene.

## [v0.0.42-beta] - 2026-12-02
- Replaced Dock long-press bottom sheet with an anchored floating pop-up menu.
- Restored Home sub-grid half-cell placement toggle and improved gesture vs. child-interaction isolation.
- Moved common Dock app auto-fill to internal initial setup only and removed the multi-color drawer background option.

## [v0.0.38-beta] - 2026-12-02
- Fixed initial setup button text contrast, removed built-in Home clock header, and added default system clock widget binding.

## [v0.0.37-beta] - 2026-12-02
- Merged update checking UI, added blurred wallpaper behind open folders, improved Dock/Home/Drawer drag interactivity, and added random wallpaper generation.

## [v0.0.36-beta] - 2026-12-02
- Matched folder preview icon styling, blurred folder wallpaper, search bar pill styling, and cross-surface Drawer/Home/Dock drag-and-drop.

## [v0.0.35-beta] - 2026-12-02
- Matched folder and drawer icon sizes and added bottom-anchored palm-reachable folder overlays.

## [v0.0.34-beta] - 2026-12-02
- Improved Create Tab/Category dialog, scoped drawer grid dimensions to grid/tab layouts, and aligned end-to-end grids.

## [v0.0.33-beta] - 2026-12-02
- Added Dark, Light, and System Default themes, dynamic drawer grids, and Category naming.

## [v0.0.32-beta] - 2026-12-02
- Added nested Settings submenus, Drawer quick-create action, Home Edit swipe handling, and a grouped visual widget picker.

## [v0.0.31-beta] - 2026-12-02
- Added live visual previews for icon sizes and a Recents-persistent Settings task.

## [v0.0.30-beta] - 2026-12-02
- Added Home edit zoom-out canvas, title-only folder menu, row × column grid inputs, and high-contrast Settings bars.

## [v0.0.29-beta] - 2026-12-02
- Added Home & Drawer dynamic grid sliders, bottom Tab navigation rail, long-press pop-up menus, and zoom-out Home drag area.

## [v0.0.28-beta] - 2026-12-02
- Replaced App Drawer mode toggle with four App Drawer styles (Horizontal Grid, Vertical Grid, Categories, Tab).

## [v0.0.27-beta] - 2026-12-02
- Added Drawer-to-Home drag handoff, folder background blur, bottom-right app placement, and Settings cleanup.

## [v0.0.26-beta] - 2026-12-02
- Added bottom clearance in multi-select mode above the action bar.

## [v0.0.25-beta] - 2026-12-02
- Added empty-space Home long-press editing, multi-app selection & batch drag, free widget placement & resizing, and bottom-half folders with an add button.

## [v0.0.24-beta] - 2026-12-02
- Moved icon size sliders into Icon Pack settings and surfaced the Dock visibility toggle.

## [v0.0.23-beta] - 2026-12-02
- Added multi-page grid-based Home canvas with free placement & folders, diagonal add-page gesture, 4-app direct folder access, immersive bottom-up folders, and factory reset.

## [v0.0.22-beta] - 2026-12-02
- Added standard vs. dynamic category App Drawer modes, loose bottom apps, multi-select Create Folder, and cross-folder drag-and-drop.

## [v0.0.21-beta] - 2026-12-02
- Added Home Free Mode, automatic post-download update prompt, and alphabetical App Drawer default.

## [v0.0.20-beta] - 2026-12-02
- Added fast category rail, smart search, multi-select manual folder sorting, and resolved Home drag vs. gesture conflicts.

## [v0.0.19-beta] - 2026-12-01
- Removed Home screen bottom alignment mode.

## [v0.0.18-beta] - 2026-12-01
- Added pinch-to-edit Home, promoted Icon Pack submenu, and unified long-press popups & drag-and-drop.

## [v0.0.17-beta] - 2026-12-01
- Standardized 2x2/2x3 folder previews, circular pill dock, folder transparency, blank-space tap to open, and folder auto-sort.

## [v0.0.16-beta] - 2026-12-01
- Restricted icon sizes per surface, removed update notifications, and added 2x2/3x3 folder sizing with bottom labels.

## [v0.0.15-beta] - 2026-12-01
- Added immersive folders, Pinch In/Out gestures, fixed drawer swipe-down, cross-page & drawer-to-home drag-and-drop, and Home item long-press menu.

## [v0.0.14-beta] - 2026-12-01
- Added 5-app Dock, per-area icon sizes, screen-wide gestures, full-screen widget picker, and Home app drag-and-drop.

## [v0.0.13-beta] - 2026-12-01
- Added Home sub-grid layout, overlap toggle, hide Home apps toggle, and auto-add new apps to Home.

## [v0.0.12-beta] - 2026-12-01
- Added widget host support, multi-page Home screen, Home long-press menu, and update notifications.

## [v0.0.11-beta] - 2026-12-01
- Added 2x2 category cards (3 direct apps + mini-cluster folder opener) and removed folder app counters.

## [v0.0.10-beta] - 2026-12-01
- Added cabinet-style drawer folders and customizable dynamic color & monochrome icon styling.

## [v0.0.9-beta] - 2026-12-01
- Added 0–100% drawer transparency, dynamic wallpaper color backgrounds, external icon pack support, and submenu Settings.

## [v0.0.1-beta – v0.0.7-beta] - 2026-12-01
- Initial release series: minimalist Home screen, standard use-case auto-categorization, list/grid App Drawer, built-in wallpapers, configurable gestures, release update checker, release signing configuration, unit test suite, and CI/CD build workflow.
