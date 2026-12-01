#!/usr/bin/env python3
"""Generate web and Android design resources from canonical JSON tokens."""
from __future__ import annotations
import argparse, json, re
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
TOKEN_FILE = ROOT / "design/tokens/tokens.json"
CSS_FILE = ROOT / "web/src/generated/tokens.css"
ANDROID_COLORS = ROOT / "android/app/src/main/res/values/keeltype_colors.xml"
ANDROID_DIMS = ROOT / "android/app/src/main/res/values/keeltype_dimensions.xml"

def load():
    data = json.loads(TOKEN_FILE.read_text(encoding="utf-8"))
    if data.get("version") != 1:
        raise ValueError("Unsupported design token version")
    for name, value in data["color"].items():
        if not re.fullmatch(r"#[0-9A-Fa-f]{6}", value):
            raise ValueError(f"Invalid colour token: {name}")
    return data

def css_name(name: str) -> str:
    return re.sub(r"(?<!^)(?=[A-Z])", "-", name).replace("_", "-").lower()

def android_name(name: str) -> str:
    return re.sub(r"(?<!^)(?=[A-Z])", "_", name).lower()

def render(data):
    css = [":root {"]
    css += [f"  --kt-color-{css_name(name)}: {value};" for name,value in data["color"].items()]
    css += [f"  --kt-space-{name}: {value}px;" for name,value in data["spacing"].items()]
    css += [f"  --kt-radius-{name}: {value}px;" for name,value in data["radius"].items()]
    css += [f"  --kt-font-{name}: {value}px;" for name,value in data["typography"]["size"].items()]
    css += [f"  --kt-key-height: {data['keyboard']['keyHeight']}px;", f"  --kt-key-gap: {data['keyboard']['keyGap']}px;", f"  --kt-key-radius: {data['keyboard']['cornerRadius']}px;", "}", ""]
    css += [f"@media (prefers-reduced-motion: reduce) {{ :root {{ --kt-motion-scale: 0; }} }}", ""]
    colors = ['<?xml version="1.0" encoding="utf-8"?>','<resources>']
    colors += [f'    <color name="kt_{android_name(name)}">{value}</color>' for name,value in data["color"].items()]
    colors += ['</resources>','']
    dims = ['<?xml version="1.0" encoding="utf-8"?>','<resources>']
    dims += [f'    <dimen name="kt_space_{name}">{value}dp</dimen>' for name,value in data["spacing"].items()]
    dims += [f'    <dimen name="kt_radius_{name}">{value}dp</dimen>' for name,value in data["radius"].items()]
    dims += [f'    <dimen name="kt_key_height">{data["keyboard"]["keyHeight"]}dp</dimen>', f'    <dimen name="kt_key_gap">{data["keyboard"]["keyGap"]}dp</dimen>', f'    <dimen name="kt_key_radius">{data["keyboard"]["cornerRadius"]}dp</dimen>', '</resources>','']
    return {CSS_FILE:"\n".join(css),ANDROID_COLORS:"\n".join(colors),ANDROID_DIMS:"\n".join(dims)}

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--check",action="store_true")
    args=parser.parse_args()
    outputs=render(load())
    stale=[]
    for path,content in outputs.items():
        if args.check:
            if not path.exists() or path.read_text(encoding="utf-8") != content: stale.append(str(path.relative_to(ROOT)))
        else:
            path.parent.mkdir(parents=True,exist_ok=True)
            path.write_text(content,encoding="utf-8")
    if stale:
        raise SystemExit("Generated design resources are stale: "+", ".join(stale))
    print("Design token outputs are current." if args.check else f"Generated {len(outputs)} design resource files.")
if __name__=="__main__": main()
