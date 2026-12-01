
# Diagram standards

KeelType architecture and workflow diagrams use a restrained monochrome editorial system informed by [cathrynlavery/diagram-design](https://github.com/cathrynlavery/diagram-design).

## Visual language

- Near-white or near-black canvas with high-contrast graphite foreground.
- Neutral grey for ordinary nodes and connections.
- One restrained sage accent reserved for the main trusted/local path.
- System sans-serif for labels and system monospace for technical metadata.
- Thin strokes, square or small-radius geometry, consistent spacing.
- No drop shadows, glossy gradients, decorative icons, external image URLs or Google Fonts.
- Delete connections that do not carry information.
- Split diagrams when a single composition becomes too dense.

## SVG contract

Every documentation SVG must be a standalone SVG with a viewBox and responsive width; use a root role="img" and aria-labelledby referencing a title and description; contain a <title> and useful <desc>; remain readable at narrow widths; use a scrollable wrapper when the diagram is too wide for a page; avoid relying on colour alone; and include no scripts, external resources, remote fonts or raster-image dependencies.

## Geometry

- Draw connectors before nodes so connectors remain behind node surfaces.
- Connect to visible node boundaries rather than arbitrary whitespace.
- Use consistent line weights and arrow markers.
- Use dashed paths for optional or asynchronous flows.
- Keep labels close to their paths without overlapping nodes.
- Keep text within node bounds and do not scale diagram geometry with non-uniform transforms.
- Use a small node count and divide lifecycle, architecture and sequence views when necessary.

## Validation

The repository validator checks SVG XML well-formedness, accessible root semantics and title/description references. Review diagrams visually at desktop and mobile widths before release.

## Reference

The source design skill documents semantic patterns, architecture, sequence, state-machine and data-flow grammars: [Diagram Design skill](https://github.com/cathrynlavery/diagram-design/blob/main/skills/diagram-design/SKILL.md).
