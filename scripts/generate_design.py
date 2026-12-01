#!/usr/bin/env python3
"""Generate the Tailwind theme and native Android resources from shared design data."""
from __future__ import annotations

import argparse
import json
import re
from pathlib import Path
from typing import Any

ROOT = Path(__file__).resolve().parents[1]
TOKEN_FILE = ROOT / "design/tokens/tokens.json"
MOTION_FILE = ROOT / "design/motion/motion.json"
THEME_FILE = ROOT / "web/src/generated/theme.css"
ANDROID_COLORS = ROOT / "android/app/src/main/res/values/keeltype_colors.xml"
ANDROID_DIMS = ROOT / "android/app/src/main/res/values/keeltype_dimensions.xml"


def read_json(path: Path) -> dict[str, Any]:
    value = json.loads(path.read_text(encoding="utf-8"))
    if not isinstance(value, dict):
        raise ValueError(f"{path.relative_to(ROOT)} must contain a JSON object")
    return value


def css_name(name: str) -> str:
    return re.sub(r"(?<!^)(?=[A-Z])", "-", name).replace("_", "-").lower()


def android_name(name: str) -> str:
    return re.sub(r"(?<!^)(?=[A-Z])", "_", name).lower()


def load() -> tuple[dict[str, Any], dict[str, Any]]:
    tokens = read_json(TOKEN_FILE)
    motion = read_json(MOTION_FILE)

    if tokens.get("version") != 1 or motion.get("version") != 1:
        raise ValueError("Unsupported design token or motion schema version")

    for name, value in tokens["color"].items():
        if not re.fullmatch(r"#[0-9A-Fa-f]{6}", value):
            raise ValueError(f"Invalid colour token: {name}")

    for name, value in motion["duration"].items():
        if not isinstance(value, int) or value < 0 or value > 2000:
            raise ValueError(f"Invalid motion duration: {name}")

    for name, value in motion["easing"].items():
        if not isinstance(value, str) or not re.fullmatch(
            r"cubic-bezier\([0-9.]+,\s*[0-9.]+,\s*[0-9.]+,\s*[0-9.]+\)", value
        ):
            raise ValueError(f"Invalid motion easing: {name}")

    return tokens, motion


def render(tokens: dict[str, Any], motion: dict[str, Any]) -> dict[Path, str]:
    theme = [
        '@import "tailwindcss";',
        "",
        "@theme static {",
    ]

    theme.extend(
        f"  --color-{css_name(name)}: {value};"
        for name, value in tokens["color"].items()
    )
    theme.extend([
        f"  --radius-key-radius: {tokens['keyboard']['cornerRadius']}px;",
        "  --spacing: 4px;",
        f"  --spacing-key-height: {tokens['keyboard']['keyHeight']}px;",
        f"  --spacing-key-gap: {tokens['keyboard']['keyGap']}px;",
        f"  --spacing-key-side-inset: {tokens['keyboard']['sideInset']}px;",
        f"  --spacing-key-row-gap: {tokens['keyboard']['rowGap']}px;",
    ])
    theme.extend(
        f"  --radius-{css_name(name)}: {value}px;"
        for name, value in tokens["radius"].items()
    )
    theme.extend([
        f"  --font-sans: {tokens['typography']['family']};",
        f"  --font-mono: {tokens['typography']['mono']};",
    ])
    theme.extend(
        f"  --text-{name}: {value}px;"
        for name, value in tokens["typography"]["size"].items()
    )

    easing = motion["easing"]["standard"]
    durations = motion["duration"]
    animations = (
        ("key-ack", "keyPress", "key-ack"),
        ("candidate-refresh", "candidate", "candidate-refresh"),
        ("control-response", "control", "control-response"),
        ("panel-transition", "panel", "panel-transition"),
        ("screen-transition", "screen", "screen-transition"),
    )
    theme.extend(
        f"  --animate-{utility}: {keyframe} {durations[duration]}ms {easing} both;"
        for utility, duration, keyframe in animations
    )
    theme.extend([
        "  --animate-motion-track: motion-track 1400ms ease-in-out infinite alternate;",
        "",
        "  @keyframes key-ack {",
        "    0%, 100% { transform: translateY(0); }",
        "    50% { transform: translateY(1px); }",
        "  }",
        "  @keyframes candidate-refresh {",
        "    from { opacity: 0.55; transform: translateY(3px); }",
        "    to { opacity: 1; transform: translateY(0); }",
        "  }",
        "  @keyframes control-response {",
        "    from { transform: scale(0.98); }",
        "    to { transform: scale(1); }",
        "  }",
        "  @keyframes panel-transition {",
        "    from { opacity: 0.7; transform: translateY(5px); }",
        "    to { opacity: 1; transform: translateY(0); }",
        "  }",
        "  @keyframes screen-transition {",
        "    from { opacity: 0.65; transform: translateY(8px); }",
        "    to { opacity: 1; transform: translateY(0); }",
        "  }",
        "  @keyframes motion-track {",
        "    from { transform: translateX(0); }",
        "    to { transform: translateX(120px); }",
        "  }",
        "}",
        "",
    ])

    colors = [
        '<?xml version="1.0" encoding="utf-8"?>',
        "<resources>",
    ]
    colors.extend(
        f'    <color name="kt_{android_name(name)}">{value}</color>'
        for name, value in tokens["color"].items()
    )
    colors.extend(["</resources>", ""])

    dimensions = [
        '<?xml version="1.0" encoding="utf-8"?>',
        "<resources>",
    ]
    dimensions.extend(
        f'    <dimen name="kt_space_{name}">{value}dp</dimen>'
        for name, value in tokens["spacing"].items()
    )
    dimensions.extend(
        f'    <dimen name="kt_radius_{name}">{value}dp</dimen>'
        for name, value in tokens["radius"].items()
    )
    dimensions.extend([
        f'    <dimen name="kt_key_height">{tokens["keyboard"]["keyHeight"]}dp</dimen>',
        f'    <dimen name="kt_key_gap">{tokens["keyboard"]["keyGap"]}dp</dimen>',
        f'    <dimen name="kt_key_side_inset">{tokens["keyboard"]["sideInset"]}dp</dimen>',
        f'    <dimen name="kt_key_row_gap">{tokens["keyboard"]["rowGap"]}dp</dimen>',
        f'    <dimen name="kt_key_radius">{tokens["keyboard"]["cornerRadius"]}dp</dimen>',
        "</resources>",
        "",
    ])

    return {
        THEME_FILE: "\n".join(theme),
        ANDROID_COLORS: "\n".join(colors),
        ANDROID_DIMS: "\n".join(dimensions),
    }


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--check", action="store_true", help="Fail when generated files are stale")
    args = parser.parse_args()
    outputs = render(*load())
    stale: list[str] = []

    for path, content in outputs.items():
        if args.check:
            if not path.is_file() or path.read_text(encoding="utf-8") != content:
                stale.append(str(path.relative_to(ROOT)))
            continue

        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_text(content, encoding="utf-8")

    if stale:
        raise SystemExit("Generated design resources are stale: " + ", ".join(stale))

    print(
        "Generated design resources are current."
        if args.check
        else f"Generated {len(outputs)} design resource files."
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
