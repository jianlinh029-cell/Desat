# Changelog

All notable changes to Desat are documented here.

## 0.1.0 — 2026-11-28

Initial release.

### Added

- 0–100% desaturation with 101 pre-generated post-effect strength levels.
- Rec.709 luma-preserving shader with chroma-based key-color protection.
- HUD isolation: only the world frame is processed.
- Iris + Sodium coexistence; tested with Iris 1.10.8, Sodium 0.8.15, and Complementary Reimagined r5.10.
- Per-dimension strength multipliers (Overworld / Nether / End).
- Presets: Movie 35%, Overcast 55%, Horror 75%, PvP 20%.
- F6 toggle, F7 preset cycle, `/desat` client commands.
- Optional Mod Menu + Cloth Config settings screen.
- MIT license.

### Known issues

- Chroma protection is screen-space, not block/entity-aware.
- No hold-to-compare key.
- Dimension multipliers only exercised in the Overworld during the recorded test.
- Performance not measured on a discrete GPU at 1080p.
