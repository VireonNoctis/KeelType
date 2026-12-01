# KeelType visual workbench

React + TypeScript + Vite workspace for the monochrome design system.

## Visual stack

- Tailwind CSS v4 is the only web styling system. Do not add handwritten component CSS or another CSS framework.
- The only CSS entry is src/generated/theme.css, produced from ../design/tokens/tokens.json and ../design/motion/motion.json by python3 ../scripts/generate_design.py.
- Three.js is used only by the lazy-loaded keycap geometry study in the workbench. It pauses when hidden/offscreen and under reduced motion, disposes GPU resources, and falls back to static Tailwind-rendered keycaps if WebGL is unavailable.
- The React workbench uses synthetic preview text only. It has no connection to live editor content, the device clipboard or personal records.

Three.js and web UI are never embedded in the Android IME. The production keyboard, onboarding and settings stay native Kotlin.

## Commands

- npm ci
- npm run dev
- npm run typecheck
- npm run build

Regenerate and check shared outputs from the repository root:

- python3 scripts/generate_design.py
- python3 scripts/generate_design.py --check
