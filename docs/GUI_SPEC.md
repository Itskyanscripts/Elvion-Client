# Elvion Client — GUI Specification

## Art direction
- Dark AMOLED base: #090711 / #11101B.
- Primary accent: electric violet #8B5CF6.
- Secondary accent: icy blue #67D5FF.
- Glass panels: translucent charcoal with subtle 1 px borders.
- Rounded corners, restrained glow, clean typography, generous spacing.
- Use consistent line icons; avoid emoji as primary icons.
- Animations should be short, smooth, and optional for low-end devices.

## Startup launcher
The startup screen must contain only:
- App icon and ELVION CLIENT wordmark.
- One dropdown labelled **Select an app**.
- One prominent **LAUNCH** button.
- Small version / creator footer.

The dropdown options are HUD Studio, Visual Settings, Visible Block Highlighter, Waypoint Book, Performance Center, Resource Pack Manager, Profiles, and Settings. Launch opens the selected app page. Back returns to the launcher.

## Navigation
Each launched app has a compact top bar with back, page title, and optional help icon. Use a left category rail on Windows and a bottom navigation strip or drawer on mobile.

## Mobile Mode
- Large touch targets (minimum 44 dp target).
- One-column cards and thumb-zone placement.
- Floating Elvion shortcut button.
- Pinned shortcuts can be moved, resized, and set to hold or toggle.
- Lock Layout prevents accidental movement.
- Separate portrait and landscape layouts.
- Optional touch feedback and reduced animation mode.

## Windows Mode
- Compact multi-column panels.
- Mouse-friendly hover and click states.
- Resizable panels and collapsible categories.
- Configurable keyboard shortcuts with conflict warnings.
- Tooltips and searchable settings.

## Reusable module card
Every setting page should use a consistent card:
- Module title, short explanation, enable switch (only when supported).
- Expand/collapse details.
- Slider with numeric value and reset.
- Dropdown for modes.
- Toggle rows.
- Color swatch / picker where relevant.
- Restore-defaults action.
- Per-module profile save.

## Search and selection
- Global search with category and setting filters.
- Multi-select lists for visible block highlighting.
- Selected items appear as removable chips.
- Each selected block can have an individual color and outline style.

## Accessibility and performance
- Scale slider, high-contrast mode, reduced motion, text size, UI opacity.
- Low-end preset disables decorative blur/glow and reduces UI animation.
- Save settings locally where supported.
