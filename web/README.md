# KeelType visual workbench

React + TypeScript + Vite workspace for the monochrome design system. It contains synthetic-only interactive keyboard prototypes, component states, motion previews and token inspection.

## Commands

- `npm install`
- `npm run dev`
- `npm run typecheck`
- `npm run build`

The workbench is not a companion account surface and is never embedded in the Android IME. It has no connection to live editor content, device clipboard or personal records. Shared tokens live in `../design/`; regenerate outputs with `python3 ../scripts/generate_design.py`.
