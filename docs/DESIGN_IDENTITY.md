# DESIGN_IDENTITY.md — SlabGauge (`com.northfield.slabgauge`)

## 1. Brand & Aesthetic Archetype
- **App Name:** SlabGauge (`SlabGauge: Card Centering Lab`)
- **Design Archetype:** **Swiss Utility** — high-precision optical metrology meets a minimalist PSA/BGS/CGC/SGC grading workbench.
- **Visual Metaphor:** Precision mechanical vernier calipers, calibrated hairline grids, high-contrast tabular digital readouts, and an unmistakable electric-cobalt / crimson-laser optical crosshair system.
- **Uniqueness Guarantee:** Built completely from scratch around a single-screen-at-a-time **4-Axis Laser Centering Canvas & Submission Ledger** paradigm — no generic dashboards, no rounded-purple cards, no bloat.

## 2. Color System (`>= 4.5:1` WCAG AA Verified)
### Light Theme (Daylight Grading Desk)
- `background` / `surface`: `#F8FAFC`
- `surfaceContainer`: `#EFF4F9`
- `surfaceContainerHigh`: `#E2E8F0`
- `onSurface`: `#0F172A` (Contrast vs `#F8FAFC` = `16.8:1`)
- `onSurfaceVariant`: `#475569` (Contrast vs `#F8FAFC` = `7.0:1`, vs `#EFF4F9` = `6.4:1`)
- `primary`: `#2563EB` (`onPrimary`: `#FFFFFF`, Contrast = `5.17:1`)
- `primaryContainer`: `#DBEAFE` (`onPrimaryContainer`: `#1E3A8A`, Contrast = `9.6:1`)
- `secondary`: `#BE123C` / `#E11D48` (`onSecondary`: `#FFFFFF`, Contrast = `4.70:1`..`6.1:1`)
- `secondaryContainer`: `#FFE4E6` (`onSecondaryContainer`: `#881337`, Contrast = `9.4:1`)
- `tertiary` (Gem-Mint Emerald): `#047857` (`onTertiary`: `#FFFFFF`, Contrast = `5.4:1`)
- `outline`: `#CBD5E1`, `outlineVariant`: `#94A3B8`

### Dark Theme (OLED Inspection Bench)
- `background` / `surface`: `#0E1117`
- `surfaceContainer`: `#161B22`
- `surfaceContainerHigh`: `#21262D`
- `onSurface`: `#F1F5F9` (Contrast vs `#0E1117` = `16.9:1`)
- `onSurfaceVariant`: `#94A3B8` (Contrast vs `#0E1117` = `7.3:1`)
- `primary`: `#60A5FA` (`onPrimary`: `#0B1120`, Contrast = `7.6:1`)
- `primaryContainer`: `#1E3A8A` (`onPrimaryContainer`: `#DBEAFE`, Contrast = `10.2:1`)
- `secondary`: `#FB7185` (`onSecondary`: `#2D0611`, Contrast = `7.1:1`)
- `secondaryContainer`: `#881337` (`onSecondaryContainer`: `#FFE4E6`, Contrast = `10.8:1`)
- `tertiary`: `#34D399` (`onTertiary`: `#022C22`, Contrast = `9.8:1`)
- `outline`: `#30363D`, `outlineVariant`: `#484F58`

### Material You Dynamic Color
- Available as an **optional toggle** in Settings (`dynamicColor = false` by default) so SlabGauge's signature Swiss Utility cobalt/crimson metrology identity is preserved on first launch and screenshots.

## 3. Typography & Tabular Numerals
- **Display & Headings:** `Space Grotesk` (`space_grotesk_regular.ttf`, `space_grotesk_medium.ttf`, `space_grotesk_bold.ttf`)
- **Metrics, Caliper Percentages, Subgrades & Currency:** `JetBrains Mono` (`jetbrains_mono_regular.ttf`, `jetbrains_mono_medium.ttf`, `jetbrains_mono_bold.ttf`) with `fontFeatureSettings = "tnum"` applied across every numeric readout, badge, and ROI figure.
- **Font Scale Resilience:** Tested at `100%` and `150%` system font scale with wrapping/flowing chips, scrollable containers, and `minHeight >= 48.dp` touch targets.

## 4. Signature Interactive Control & Haptics
- **`LaserCenteringCanvas`**: Custom Compose `Canvas` rendering either a loaded/captured card photo (with perspective tilt rotation `-5.0°..+5.0°` and 4-corner zoom loupe) or a high-contrast Swiss reference card slab.
  - **4 Outer Edge Guides** (Electric Cobalt `#2563EB`/`#60A5FA`) and **4 Inner Print-Frame Guides** (Crimson Laser `#E11D48`/`#FB7185`).
  - Direct pointer dragging on any guide handle + a **Sub-Pixel Nudge D-Pad** (`0.1%` precision steps) for the selected guide.
  - Live floating `L:R` / `T:B` ratio pill + deterministic **PSA / BGS / CGC / SGC** centering grade chips.
  - `HapticFeedbackType.TextHandleMove` when nudging guides or crossing center `50.0%` snap points, and `HapticFeedbackType.LongPress` when saving to Binder.

## 5. Navigation & Native Android Superpowers
- **UX Paradigm:** **4-Axis Laser Centering Canvas & Submission Ledger** (`Caliper` -> `ROI Lab` -> `Binder` -> `Settings`). Adaptive `NavigationBar` on compact screens and `NavigationRail` on expanded screens.
- **Native Superpowers:**
  1. **Jetpack Glance Widget (`SlabGaugeWidget`)**: Home-screen Submission Queue & Binder Summary widget showing queued cards, Gem-Mint count, total declared value, and one-tap launch into Caliper or Binder.
  2. **Android Share-Sheet Image Receiver (`ACTION_SEND` `image/*`)** + **App Shortcuts (`shortcuts.xml`)** for instant card photo intake from gallery or camera apps.
