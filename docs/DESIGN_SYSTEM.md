# Design System — Vihaan Personal Portfolio

All visual tokens, dimensions, typography, and surface styles below are measured directly from the primary mobile reference (`https://linktree-replica.vihaanlabs.workers.dev/mobile/mobile.css`) and supplemented by the digital visiting card (`https://virtual-card.vihaanlabs.workers.dev/`).

---

## 1. Color Palette

### Primary Portfolio (`mobile.css`)
| Token | Value | Usage |
|---|---|---|
| `BgBase` | `#06060A` | Root screen background |
| `BgGlowTop` | `rgba(109, 40, 217, 0.54)` → `rgba(67, 56, 202, 0.28)` | Top atmospheric radial glow |
| `BgGlowBottom` | `rgba(91, 33, 182, 0.60)` → `rgba(79, 70, 229, 0.30)` | Bottom atmospheric radial glow |
| `TextPrimary` | `#FFFFFF` | Name, card titles, primary values |
| `TextSecondary` | `#D4D8E8` | About summary, social subtitles, project description |
| `TextMuted` | `#A7B0C8` | Panel eyebrows (`ABOUT`, `FEATURED PROJECT`, `GET IN TOUCH`), contact label, arrows |
| `TextSilver` | `#C4CEDB` | Project CTA (`VIEW ON GITHUB`), footer signature (`0.84` alpha) |
| `AccentBright` | `#C4B5FD` | Platform icons, project quote, focus ring |
| `SurfaceTop` | `rgba(124, 58, 237, 0.14)` | Glass card gradient start |
| `SurfaceBottom` | `rgba(14, 15, 26, 0.78)` | Glass card gradient end |
| `BorderSubtle` | `rgba(167, 139, 250, 0.22)` | Card `1dp` border |
| `CardReflectionTop` | `rgba(196, 181, 253, 0.18)` | Top inner edge highlight |
| `ContactItemBg` | `rgba(124, 58, 237, 0.08)` | Email row container fill |
| `ContactItemBorder` | `rgba(167, 139, 250, 0.18)` | Email row container border |
| `CopyButtonBg` | `rgba(124, 58, 237, 0.22)` | Copy email button fill |
| `CopyButtonBorder` | `rgba(196, 181, 253, 0.28)` | Copy email button border |
| `CopyButtonText` | `#F5F3FF` | Copy button label |
| `FooterDivider` | `rgba(255, 255, 255, 0.07)` | `1dp` top hairline on footer |
| `FooterTagline` | `#8F97A8` | `"Learning · Building · Exploring"` |
| `FooterCopyright` | `#6D7484` | `"© 2026 Vihaan Shah"` |

### Opening Visiting Card (`virtual-card`)
| Token | Value | Usage |
|---|---|---|
| `CardBgStart` | `rgba(25, 43, 62, 0.88)` | Visiting card glass gradient start |
| `CardBgMid` | `rgba(10, 17, 33, 0.92)` | Visiting card glass gradient mid |
| `CardBgEnd` | `rgba(25, 23, 52, 0.90)` | Visiting card glass gradient end |
| `CardBorder` | `rgba(145, 220, 238, 0.27)` | Visiting card `1dp` border |
| `CardCyan` | `#57E6F5` | Accent line start, orb glow |
| `CardViolet` | `#9B7CFF` | Accent line end, ambient glow |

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
