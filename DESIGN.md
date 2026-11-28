DESIGN.md

# WarJen Barbershop — Design System

## 1. Visual Direction
* **Aesthetic:** Classic barbershop heritage paired with clean, dark-mode mobile UI precision.
* **Surface & Depth Rules:** Reject neon gradients, heavy glassmorphism, and blurry drop shadows on dark surfaces. Create depth through tonal surface layering and subtle `1dp` hairline borders.
* **UI Copy:** Keep all screen text straightforward and practical—no pretentious or archaic wording.

## 2. Canonical Color Tokens (`Color.kt`)
Use these exact hex values exclusively:

```yaml
colors:
  # Core Surfaces
  background: '#131315'                # Matte Obsidian (base canvas)
  on-background: '#e5e1e4'             # Warm Cream
  surface: '#131315'
  surface-dim: '#131315'
  surface-container-lowest: '#0e0e10'  # Recessed inputs & wells
  surface-container-low: '#1b1b1d'     # Secondary containers & status badges
  surface-container: '#1f1f21'         # Level 1 cards & sheets
  surface-container-high: '#2a2a2c'    # Level 2 modals, popovers & hover states
  surface-container-highest: '#353437' # Dividers & active chips
  surface-bright: '#39393b'
  surface-variant: '#353437'
  on-surface: '#e5e1e4'                # Primary text & headers
  on-surface-variant: '#d3c4b6'        # Subdued body text & secondary copy
  inverse-surface: '#e5e1e4'
  inverse-on-surface: '#303032'

  # Brand & Accents
  primary: '#edbe85'                   # Antique Brass (CTAs, active states, highlights)
  on-primary: '#462a00'                # Dark bronze text on primary containers (use #131315 for primary CTA buttons)
  primary-container: '#c89d67'         # Pressed / container brass
  on-primary-container: '#523407'
  primary-fixed: '#ffddb7'
  primary-fixed-dim: '#edbe85'
  on-primary-fixed: '#2a1700'
  on-primary-fixed-variant: '#604013'
  inverse-primary: '#7b5728'
  surface-tint: '#edbe85'

  secondary: '#c6c6cb'                 # Muted Slate (secondary labels, inactive icons)
  on-secondary: '#2f3034'
  secondary-container: '#45474b'
  on-secondary-container: '#b4b5ba'
  secondary-fixed: '#e2e2e7'
  secondary-fixed-dim: '#c6c6cb'
  on-secondary-fixed: '#1a1c1f'
  on-secondary-fixed-variant: '#45474b'

  tertiary: '#ecbf84'                  # Warm Amber (ratings, stars, badge accents)
  on-tertiary: '#452b00'
  tertiary-container: '#c79d65'
  on-tertiary-container: '#513405'
  tertiary-fixed: '#ffddb4'
  tertiary-fixed-dim: '#ecbf84'
  on-tertiary-fixed: '#291800'
  on-tertiary-fixed-variant: '#5f4111'

  # Borders & Outlines
  outline: '#9b8f81'                   # Default 1dp hairline borders & input outlines
  outline-variant: '#4f453a'           # Subtle brass-tinted card & active borders

  # Semantic Status
  error: '#ffb4ab'
  on-error: '#690005'
  error-container: '#93000a'
  on-error-container: '#ffdad6'