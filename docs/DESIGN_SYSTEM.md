# AnyRotate Website — Design System

## Brand Identity
**Product**: AnyRotate — Lightweight Android Screen Rotation Controller
**Tagline**: Force true Reverse Portrait (180°) and AnyAuto (4-way) across supported Android apps — with zero root, zero Accessibility Service, and zero ADB.
**Personality**: Technical but approachable, privacy-first, minimal, powerful, trustworthy.

---

## Color System (OKLCH)

### Core Palette
| Role | OKLCH | Hex (fallback) | Usage |
|------|-------|----------------|-------|
| **Background** | `oklch(0.08 0 0)` | `#111315` | Deep charcoal page background |
| **Surface** | `oklch(0.12 0 0)` | `#1a1d1f` | Cards, panels, elevated elements |
| **Surface Elevated** | `oklch(0.16 0 0)` | `#24282b` | Hover states, modals |
| **Border** | `oklch(0.22 0 0)` | `#32373b` | Dividers, input borders |
| **Text Primary** | `oklch(0.96 0 0)` | `#f2f4f5` | Headlines, body text |
| **Text Secondary** | `oklch(0.68 0 0)` | `#9ca3a8` | Descriptions, meta text |
| **Text Muted** | `oklch(0.48 0 0)` | `#6b7075` | Placeholders, disabled |

### Accent — Emerald (Brand)
| Role | OKLCH | Hex (fallback) | Usage |
|------|-------|----------------|-------|
| **Accent Base** | `oklch(0.58 0.18 152)` | `#1db980` | Primary CTAs, active states, focus rings |
| **Accent Soft** | `oklch(0.72 0.12 152)` | `#4de3a6` | Hover, subtle backgrounds |
| **Accent Muted** | `oklch(0.32 0.08 152)` | `#146b45` | Borders, subtle indicators |
| **Accent Glow** | `oklch(0.58 0.18 152 / 0.35)` | `rgba(29,185,128,0.35)` | Shadows, glows, focus-visible |

### Semantic
| Role | OKLCH | Hex | Usage |
|------|-------|-----|-------|
| **Success** | `oklch(0.58 0.18 152)` | `#1db980` | Enabled states, checkmarks |
| **Warning** | `oklch(0.72 0.18 85)` | `#e8b84d` | Pending states |
| **Error** | `oklch(0.58 0.22 25)` | `#e85d4d` | Destructive actions |

### Light Mode (auto via `@media (prefers-color-scheme: light)`)
| Role | OKLCH | Hex |
|------|-------|-----|
| **Background** | `oklch(0.98 0 0)` | `#fafafa` |
| **Surface** | `oklch(1 0 0)` | `#ffffff` |
| **Surface Elevated** | `oklch(0.96 0 0)` | `#f3f3f3` |
| **Border** | `oklch(0.88 0 0)` | `#e0e0e0` |
| **Text Primary** | `oklch(0.12 0 0)` | `#1a1d1f` |
| **Text Secondary** | `oklch(0.38 0 0)` | `#555` |
| **Text Muted** | `oklch(0.55 0 0)` | `#888` |
| **Accent Base** | `oklch(0.48 0.16 152)` | `#149b6a` |
| **Accent Soft** | `oklch(0.65 0.14 152)` | `#2fd892` |

---

## Typography

### Font Stack
```css
/* Display / Headlines — distinctive, geometric, technical */
--font-display: "Space Grotesk", "Syne", ui-sans-serif, system-ui;

/* UI / Body — readable, neutral, humanist */
--font-ui: "DM Sans", "Inter", ui-sans-serif, system-ui;

/* Mono — code, version numbers, technical specs */
--font-mono: "JetBrains Mono", "Fira Code", ui-monospace, monospace;
```

### Scale (Fluid, clamp-based)
| Token | Mobile | Desktop | Usage |
|-------|--------|---------|-------|
| `--text-xs` | `0.7rem` | `0.7rem` | Labels, badges |
| `--text-sm` | `0.8125rem` | `0.8125rem` | Captions, meta |
| `--text-base` | `0.9375rem` | `1rem` | Body text |
| `--text-lg` | `1.125rem` | `1.125rem` | Lead paragraphs |
| `--text-xl` | `1.5rem` | `1.75rem` | Section headlines |
| `--text-2xl` | `2rem` | `2.5rem` | Page title |
| `--text-3xl` | `2.75rem` | `3.5rem` | Hero headline |
| `--text-4xl` | `3.5rem` | `5rem` | Hero (large screens) |

### Weights
- **Regular**: 400 (body)
- **Medium**: 500 (emphasis)
- **Semibold**: 600 (subheads)
- **Bold**: 700 (headlines)
- **Extrabold**: 800 (hero)

---

## Spacing System
Base unit: `4px` (0.25rem)

| Token | Value | Usage |
|-------|-------|-------|
| `--space-1` | `0.25rem` | Tight gaps |
| `--space-2` | `0.5rem` | Small gaps |
| `--space-3` | `0.75rem` | Default gaps |
| `--space-4` | `1rem` | Medium gaps |
| `--space-5` | `1.5rem` | Section padding |
| `--space-6` | `2rem` | Large gaps |
| `--space-8` | `3rem` | Section margins |
| `--space-10` | `4rem` | Hero padding |
| `--space-12` | `6rem` | Page margins |

---

## Border Radius
| Token | Value | Usage |
|-------|-------|-------|
| `--radius-sm` | `4px` | Buttons, badges, inputs |
| `--radius-md` | `8px` | Cards, panels |
| `--radius-lg` | `12px` | Modals, large cards |
| `--radius-xl` | `16px` | Hero containers |
| `--radius-full` | `9999px` | Pills, avatars |

---

## Shadows & Elevation
| Token | Value | Usage |
|-------|-------|-------|
| `--shadow-sm` | `0 1px 2px oklch(0 0 0 / 0.3)` | Subtle depth |
| `--shadow-md` | `0 4px 12px oklch(0 0 0 / 0.35)` | Cards |
| `--shadow-lg` | `0 12px 32px oklch(0 0 0 / 0.4)` | Modals, dropdowns |
| `--shadow-glow` | `0 0 24px var(--accent-glow)` | Focus, active states |

---

## Motion
| Token | Value | Usage |
|-------|-------|-------|
| `--duration-fast` | `120ms` | Hover, tap feedback |
| `--duration-base` | `200ms` | Transitions, reveals |
| `--duration-slow` | `350ms` | Modals, complex enters |
| `--ease-out` | `cubic-bezier(0.22, 1, 0.36, 1)` | Default easing |
| `--ease-spring` | `cubic-bezier(0.34, 1.56, 0.64, 1)` | Playful enters |

---

## Breakpoints
| Token | Value |
|-------|-------|
| `--bp-sm` | `480px` |
| `--bp-md` | `768px` |
| `--bp-lg` | `1024px` |
| `--bp-xl` | `1280px` |
| `--bp-2xl` | `1536px` |

---

## Component Patterns

### Buttons
- **Primary**: Accent base bg, white text, `--radius-sm`, `--shadow-sm`, hover→accents soft, active→scale(0.98)
- **Secondary**: Transparent bg, border accent base, text accent base, hover→accent base bg
- **Ghost**: Transparent, text primary, hover→surface elevated
- **Disabled**: Opacity 0.4, cursor not-allowed

### Cards
- Surface bg, border 1px solid border color, `--radius-md`, `--shadow-sm`
- Hover: border→accent muted, `--shadow-md`, translateY(-2px)

### Links
- Text accent base, underline on hover only (not by default)
- Visited: same color (no purple)

### Focus Visible
- Outline: `2px solid var(--accent-base)`, outline-offset: `2px`
- Never remove focus styles

---

## Anti-Cliché Rules (Enforced)
- ❌ No Inter as primary font
- ❌ No blue (#3b82f6) as primary accent
- ❌ No purple-pink gradients
- ❌ No large-radius cards (16px+ everywhere)
- ❌ No emoji as icons in production UI
- ❌ No fabricated testimonials
- ❌ No generic "hero with centered text + two buttons"
- ❌ No random blob decorations
- ✅ Every color derived from OKLCH system
- ✅ Every spacing token from scale
- ✅ Motion respects `prefers-reduced-motion`
- ✅ Semantic HTML, accessible by default

---

## Asset Strategy
- **Hero illustration**: Use existing `hero.svg` (custom, brand-specific)
- **Modes strip**: Use existing `modes-strip.svg`
- **Logo**: `anyrotate_logo_clean.png` from app resources
- **Icons**: Lucide (via inline SVG) — consistent stroke weight, 24×24
- **Phone mockups**: CSS-only or minimal SVG, no stock photos
- **No placeholder images** — honest `[icon]` markers during dev

---

## Page Sections (Information Architecture)

1. **Hero** — Logo, headline, subhead, primary CTA (Download), secondary CTA (GitHub), version badge
2. **Trust Bar** — Key stats: 5 modes, 0 root, 0 ADB, 100% privacy
3. **Features Grid** — 4 cards with icons, headlines, descriptions
4. **Modes Showcase** — Visual strip (modes-strip.svg) + interactive mode cards
5. **How It Works** — Technical diagram (simplified), 3-step process
6. **Permissions & Privacy** — Table, honest disclosure
7. **Download / Release** — Latest version card, download button, changelog link
8. **Footer** — GitHub, license, privacy, version