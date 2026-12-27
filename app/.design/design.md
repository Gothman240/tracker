---
name: Compás
colors:
  surface: '#180f23'
  surface-dim: '#180f23'
  surface-bright: '#3f354b'
  surface-container-lowest: '#130a1e'
  surface-container-low: '#21172c'
  surface-container: '#251b30'
  surface-container-high: '#30263b'
  surface-container-highest: '#3b3046'
  on-surface: '#edddfa'
  on-surface-variant: '#cdc3d2'
  inverse-surface: '#edddfa'
  inverse-on-surface: '#362c42'
  outline: '#968e9c'
  outline-variant: '#4b4451'
  surface-tint: '#d8b9ff'
  primary: '#dbbeff'
  on-primary: '#421575'
  primary-container: '#c69bff'
  on-primary-container: '#542b88'
  inverse-primary: '#724aa7'
  secondary: '#b3d344'
  on-secondary: '#293500'
  secondary-container: '#7e9c02'
  on-secondary-container: '#232d00'
  tertiary: '#d8bfff'
  on-tertiary: '#41008b'
  tertiary-container: '#c19dff'
  on-tertiary-container: '#5700b6'
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'
  primary-fixed: '#eddcff'
  primary-fixed-dim: '#d8b9ff'
  on-primary-fixed: '#290055'
  on-primary-fixed-variant: '#59318d'
  secondary-fixed: '#cef05e'
  secondary-fixed-dim: '#b3d344'
  on-secondary-fixed: '#171e00'
  on-secondary-fixed-variant: '#3d4d00'
  tertiary-fixed: '#ebdcff'
  tertiary-fixed-dim: '#d4bbff'
  on-tertiary-fixed: '#270058'
  on-tertiary-fixed-variant: '#5d00c2'
  background: '#180f23'
  on-background: '#edddfa'
  surface-variant: '#3b3046'
typography:
  display-lg:
    fontFamily: Space Grotesk
    fontSize: 56px
    fontWeight: '700'
    lineHeight: 60px
    letterSpacing: -0.02em
  display-lg-mobile:
    fontFamily: Space Grotesk
    fontSize: 40px
    fontWeight: '700'
    lineHeight: 44px
    letterSpacing: -0.02em
  headline-lg:
    fontFamily: Space Grotesk
    fontSize: 32px
    fontWeight: '700'
    lineHeight: 38px
    letterSpacing: -0.015em
  headline-md:
    fontFamily: Space Grotesk
    fontSize: 26px
    fontWeight: '700'
    lineHeight: 32px
    letterSpacing: -0.01em
  headline-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 22px
    fontWeight: '800'
    lineHeight: 28px
  title-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 18px
    fontWeight: '700'
    lineHeight: 24px
  title-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '700'
    lineHeight: 22px
  body-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 16px
    fontWeight: '500'
    lineHeight: 24px
  body-md:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '500'
    lineHeight: 20px
  label-lg:
    fontFamily: Plus Jakarta Sans
    fontSize: 14px
    fontWeight: '700'
    lineHeight: 20px
    letterSpacing: 0.02em
  label-sm:
    fontFamily: Plus Jakarta Sans
    fontSize: 12px
    fontWeight: '700'
    lineHeight: 16px
    letterSpacing: 0.04em
rounded:
  sm: 0.25rem
  DEFAULT: 0.5rem
  md: 0.75rem
  lg: 1rem
  xl: 1.5rem
  full: 9999px
spacing:
  gutter: 1rem
  margin: 1.25rem
  space-xs: 0.25rem
  space-sm: 0.5rem
  space-md: 1rem
  space-lg: 1.5rem
  space-xl: 2rem
---

## Brand & Style

This design system powers Compás, a bold culinary companion Android app built for home cooks and kitchen explorers who want high-energy, tactile guidance while cooking. The experience should feel electric, confident, and immediate—combining editorial clarity with playful, kinetic feedback that remains legible at a glance from across a kitchen counter.

The aesthetic blends **Material 3 Expressive** with **High-Contrast / Bold** geometric color-blocking. Deep, atmospheric plum surfaces anchor the screen, allowing vibrant electric lavender and neon acid lime accents to pop with unmistakable hierarchy. Mixed-shape button groups (combining circles and squircles), wavy/scalloped progress indicators, and generous 28dp rounded cards give the interface a distinct, tactile rhythm.

## Colors

The design system defaults to **dark mode**, built on an ultra-deep eggplant/plum canvas (`#160D21`) with primary text in crisp, tinted off-white (`#F5EEFF`) for effortless legibility in low-light or steamy kitchen environments.

- **Primary (`#C69BFF`)**: Vibrant electric lavender used for primary actions, active states, and key interactive highlights, paired with `#1A092E` (`onPrimary`) for high-contrast text and icons.
- **Secondary (`#D6F865`)**: Neon acid lime reserved for high-priority culinary cues—such as active timers, completion states, and energetic callouts—paired with `#161F00` (`onSecondary`).
- **Tertiary (`#8E44FF`)**: Intense violet used for expressive color-blocking, secondary badges, and decorative accents.
- **Surfaces**: The base background is `#160D21`, stepping up to `#241635` for standard elevated cards and `#311F47` for highest-emphasis containers, bottom sheets, and active controls.

## Typography

The typographic hierarchy pairs **Space Grotesk** for bold, geometric display numbers and editorial titles with **Plus Jakarta Sans** for ultra-bold subheadings, readable recipe steps, and crisp UI labels.

- **Timers & Measurements**: All countdowns, temperatures, and ingredient quantities using `display-lg`, `headline-lg`, or `title-lg` must apply `font-variant-numeric: tabular-nums` so digits remain rock-steady during live countdowns.
- **Responsive Scaling**: Large display styles (`display-lg`) scale down to `display-lg-mobile` on compact phone viewports to preserve breathing room around recipe imagery and controls.

## Layout & Spacing

The design system uses a **fluid grid** that adapts naturally across Android form factors:
- **Mobile (compact)**: 4-column fluid grid with `1rem` (`16dp`) gutters and `1.25rem` (`20dp`) outer margins.
- **Tablet (medium)**: 8-column fluid grid with `1.25rem` (`20dp`) gutters and `2rem` (`32dp`) outer margins, allowing side-by-side ingredient lists and step-by-step instructions.
- **Desktop / Foldables (expanded)**: 12-column fluid grid with `1.5rem` (`24dp`) gutters, keeping interactive cooking controls anchored within comfortable thumb reach.

Generous internal card padding (`space-lg`) ensures bold color-blocked surfaces never feel cramped.

## Elevation & Depth

Hierarchy is communicated primarily through **tonal layers** rather than drop shadows. Surfaces step cleanly from the `#160D21` canvas to `#241635` for primary cards and `#311F47` for floating bars, active timers, and modal sheets.

Where additional separation is needed—such as overlapping floating action buttons or active timer pills—use subtle, low-opacity tinted outlines (`#F5EEFF` at 12% opacity) or crisp geometric color-blocking to maintain high contrast without muddying the dark plum palette.

## Shapes

The shape language is **Rounded** with expressive, oversized geometry. Primary content cards use a generous `28dp` (`1.75rem`) corner radius, creating soft, tactile containers that contrast with the high-energy typography inside.

Interactive controls embrace **mixed-shape grouping**: pair full circles (for icon-only actions like play/pause or step completion) with squircles (`16dp`–`20dp` radius) for primary text-and-icon buttons.

## Components

All icons use **Material Symbols Rounded** with a slightly heavier weight (`500`–`600`) to match the bold typography.

- **Buttons & Mixed-Shape Groups**: Primary buttons use `#C69BFF` with `#1A092E` text in a squircle or pill shape. Group related actions—such as timer controls—by pairing a circular icon button with an adjacent squircle primary action.
- **Cards**: Recipe and step cards use `#241635` (or `#311F47` when active) with `28dp` rounded corners, `space-lg` padding, and bold geometric color-blocking for category tags or prep-time badges.
- **Progress Indicators**: Use **wavy/scalloped linear and circular progress indicators** in `#D6F865` (neon acid lime) over a `#311F47` track for active cooking timers and step completion.
- **Chips**: Filter and ingredient chips use pill shapes (`#241635` unselected, `#C69BFF` with `#1A092E` text when selected).
- **Lists**: Ingredient and instruction rows use generous vertical spacing (`space-md`), with circular checkboxes that fill with `#D6F865` when checked off.
- **Input Fields**: Search and note fields use `#241635` fills, `16dp` rounded corners, and `#C69BFF` focus rings.
- **Checkboxes & Radio Buttons**: Oversized touch targets (`48dp` minimum) with `#C69BFF` or `#D6F865` active fills for effortless tapping with wet or messy hands.