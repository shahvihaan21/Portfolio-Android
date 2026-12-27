# Design System — Vihaan Personal Portfolio

All visual tokens, dimensions, typography, and surface styles below are measured directly from the primary mobile reference (`https://linktree-replica.vihaanlabs.workers.dev/mobile/mobile.css`) and supplemented by the digital visiting card (`https://virtual-card.vihaanlabs.workers.dev/`).

---

## 1. Color Palette

### Current app theme — Charcoal & Deep Navy
The app uses the palette selected on 27 December 2026. Keep the two core colors consistent across all destinations and shared components.

| Token | Value | Usage |
|---|---|---|
| `BgBase` | `#0A1A2F` | Deep-navy root background |
| `Surface / panel` | `#1F1F1F` | Charcoal glass-card and panel foundation |
| `BgGlow*` | Muted charcoal / navy transparency | Restrained atmospheric depth; no teal, cyan, or violet cast |
| `TextPrimary` | `#F4F5F7` | Primary text |
| `TextSecondary` | `#D4D9E0` | Body and supporting text |
| `TextMuted` | `#9AA5B3` | Secondary labels |
| `AccentBright` | `#DCE5F0` | Icons, selected states, and emphasis |
| `BorderSubtle` | `#4D8798AD` | Low-contrast panel outline |
| `CopyButtonBg` | `#552B405A` | Action-chip fill |
| `FooterDivider` | `#24FFFFFF` | Footer separator |

### Opening Visiting Card
| Token | Value | Usage |
|---|---|---|
| `CardFaceStart` | `#1F1F1F` | Charcoal card edge |
| `CardFaceMid` | `#0A1A2F` | Deep-navy card center |
| `CardFaceEnd` | `#1F1F1F` | Charcoal card edge |
| `CardBorder` | Muted blue-grey | Subtle card outline |
| `CardCyan` / `CardViolet` | Soft white / blue-grey | Neutral decorative highlights; no saturated cyan or violet |

---

## 2. Typography

Font families bundled in `app/src/main/res/font/`:
- **Sora** (`sora_semibold.ttf`, `sora_bold.ttf`): Identity name, social card titles, panel eyebrows, project title.
- **Inter** (`inter.ttf`): Summary body, project description.
- **DM Sans** (`dm_sans.ttf`): Social subtitles, contact label/value, copy button, project quote/CTA, footer tagline/copyright.
- **Allura** (`allura_regular.ttf`): Footer signature (`"Vihaan"`).

| Element | Font | Size | Weight | Line Height / Tracking |
|---|---|---|---|---|
| Profile Name (`Vihaan Shah`) | Sora | `28sp` (clamp 26–31) | Bold (700) | `1.1x`, `-0.04em` |
| Social Card Title | Sora | `14.5sp` | SemiBold (600) | `-0.015em` |
| Social Card Subtitle | DM Sans | `12sp` | Regular (400) | `1.35x` |
| Panel Eyebrow (`ABOUT`, etc.) | Sora | `11sp` | Bold (700) | `0.16em` |
| Summary Text | Inter | `14.5sp` | Regular (400) | `1.7x`, `-0.005em` |
| Project Title (`AirKeys`) | Sora | `18sp` | Bold (700) | `-0.02em` |
| Project Quote | DM Sans | `14sp` | Medium (500) | `1.5x` |
| Project Description | Inter | `13.5sp` | Regular (400) | `1.65x` |
| Project CTA | DM Sans | `12sp` | SemiBold (600) | `0.10em` |
| Contact Label (`EMAIL`) | DM Sans | `11sp` | SemiBold (600) | `0.08em` |
| Contact Value | DM Sans | `15sp` | Medium (500) | — |
| Copy Button | DM Sans | `13sp` | Medium (500) | — |
| Footer Signature (`Vihaan`) | Allura | `38sp` (clamp 36–42) | Regular (400) | `1.05x` |
| Footer Tagline | DM Sans | `12sp` | Regular (400) | `0.02em` |
| Footer Copyright | DM Sans | `11sp` | Regular (400) | — |

---

## 3. Layout, Spacing & Corner Radii

- **Page Shell Padding**: `40dp` top (plus system status bar inset), `20dp` horizontal, `44dp` bottom (plus navigation bar inset).
- **Content Max Width**: `440dp` (centered on wider/tablet screens).
- **Section Vertical Gap**: `26dp`.
- **Avatar**: `108dp` circle, `1dp` border `rgba(196, 181, 253, 0.38)`, `6dp` outer halo `rgba(124, 58, 237, 0.12)`, `18dp` gap below to Name.
- **Social Grid**: 2 equal columns, `12dp` horizontal gap, `84dp` min-height, `16dp` corner radius, `13dp` vertical / `12dp` horizontal padding. Thumbnail `36dp` square with `10dp` corner radius.
- **Summary & Contact Panels**: `18dp` corner radius, `22dp` vertical / `20dp` horizontal padding.
- **Contact Inner Row**: `14dp` corner radius, `14dp` vertical / `16dp` horizontal padding. Copy button `minWidth = 64dp`, `minHeight = 40dp`, `10dp` radius.
- **Project Card**: `16dp` corner radius, `13dp` vertical / `14dp` horizontal padding, `14dp` internal gap, `12dp` media corner radius.
- **Footer**: `8dp` extra top margin, `26dp` top padding below `1dp` divider, `8dp` internal gap.
