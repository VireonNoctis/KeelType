# Design system

- Status: Phase 1 foundations implemented; production keyboard styling pending
- Direction: premium monochrome, Nothing-inspired, with Lemegeton v3 interaction and component craft
- Last reviewed: 2026-12-01

## Design intent

KeelType should feel precise, tactile and calm. Use near-black, white, graphite and neutral greys, with surface separation, readable type and purposeful motion. Dot-matrix and geometric details may appear as small identity cues, never as a replacement for legible labels.

Treat these references as inspiration. Build original KeelType components; do not copy proprietary logos, icons, layouts, fonts or assets. Premium describes fit and finish, not a paid tier or locked feature.

## Ownership

| Layer | Responsibility |
| --- | --- |
| Shared design source | Canonical palette, type, spacing, key geometry, radii, focus and motion |
| React workbench | Visual authoring, component states, interactive prototypes and device previews |
| Android production UI | Actual keyboard, onboarding and settings, implemented natively in Kotlin |
| Web companion | Documentation and optional device/sync management |

React + TypeScript is a core design tool. It does not render the live Android keyboard and is not embedded by WebView or React Native. The workbench validates visuals; native components implement the production UI.

## Single source of truth

Author shared values in `design/tokens/tokens.json` and `design/motion/motion.json`. The workbench reads the generated web CSS; `scripts/generate_design.py` creates Android resources and web CSS variables.

- Never hand-maintain matching token values in multiple runtimes.
- Generated resources are outputs, not another source of truth.
- Token schemas validate types, ranges and semantic roles.
- Keep the system compact; do not create tokens for every one-off pixel.
- A token update changes React previews and native output together.

## Visual foundations

### Colour

Define semantic roles for canvas, surface, raised surface, key surface, primary/secondary/disabled text, hairlines, focus, selection, success, warning and error. The base system is neutral monochrome. Status is also communicated with text, shape or accessible labels. Avoid neon gradients, rainbow themes and colour-only indicators.

### Typography

Use local licensed fonts or system fallbacks. Never request Google Fonts or any remote font service. Body text must respect Android font scaling. Monospace is reserved for technical labels and tabular values. Pixel/dot-matrix type is only for short decorative labels, never key legends or accessibility-critical content.

Font files are added only after licence, script coverage, size and fallback review.

### Geometry and icons

- Stable key geometry within each layout; no key jumps when candidates update.
- Comfortable touch targets, generally at least 48dp for general controls where the keyboard form factor permits.
- Coherent small-radius surfaces, thin borders, optical icon alignment and clear spacing.
- Respect safe areas, gesture navigation and device insets.
- One local SVG/vector icon family; no emoji glyphs as navigation icons.
- Floating, one-handed and split layouts retain reachable targets.

## Motion

Motion acknowledges action or explains a transition; it must never delay text entry.

| Interaction | Initial target | Purpose |
| --- | ---: | --- |
| Key acknowledgement | 60–90ms | Immediate pressed-state feedback |
| Candidate refresh | 80–120ms | Subtle feedback without layout movement |
| Control response | ~120ms | Toggle/chip/icon confirmation |
| Context panel | ~160ms | Toolbar and panel transitions |
| Screen transition | 180–220ms | Setup/settings navigation |

Rules:

- No layout shift during key presses or candidate updates.
- No spring overshoot on individual keys.
- No continuous decorative animation while typing.
- Transitions are interruptible and cancelled when the IME session changes.
- Respect Android animator scale and reduced-motion settings.
- Reduced motion uses immediate state change or a brief opacity transition.
- Sound and haptics obey user and system settings.

## React visual workbench

The workbench is an engineering tool, not a marketing microsite. It uses React + TypeScript with Tailwind CSS v4 as the only web styling system. Handwritten component stylesheets are not permitted; the only CSS entry is generated from the shared design token and motion sources. The initial interface includes an interactive keyboard studio, component-state gallery, responsive device previews, motion controls and token inspection. All editor text shown is synthetic and local to the preview.

Three.js is used only for the isolated, lazy-loaded 3D keycap study in the React workbench. Its render loop pauses when the preview leaves the viewport or the page is hidden, obeys the workbench reduced-motion control and OS preference, and has a static unavailable fallback. Three.js is never loaded by Android, the IME, native settings or the per-key path.

## Quality gates

A design change is accepted only when monochrome contrast, font scaling, screen-reader labels, touch input, reduced-motion behaviour and native implementation feasibility are checked. React preview and Android token output must agree. The lowest-memory supported device must retain responsive typing.
