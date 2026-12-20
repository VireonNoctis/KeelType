#!/usr/bin/env python3
"""Validate KeelType's repository contract with Python's standard library."""

from __future__ import annotations

import json
import re
import sys
import subprocess
import xml.etree.ElementTree as ET
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
CONFIG_FILES = (
    ".devcontainer/devcontainer.json",
    ".vscode/extensions.json",
    ".vscode/settings.json",
    "design/tokens/tokens.json",
    "design/tokens/tokens.schema.json",
    "design/motion/motion.json",
    "web/package.json",
    "web/tsconfig.app.json",

)

REQUIRED_FILES = (
    "README.md",
    "AGENTS.md",
    "docs/PRODUCT_SPEC.md",
    "docs/FEATURE_CATALOG.md",
    "docs/GETTING_STARTED.md",
    "docs/APP_MAP.md",
    "docs/PROJECT_MAP.md",
    "docs/DESIGN_SYSTEM.md",
    "docs/DEVICE_SUPPORT.md",
    "docs/ARCHITECTURE.md",
    "docs/INPUT_PIPELINE.md",
    "docs/SECURITY_MODEL.md",
    "docs/PRIVACY.md",
    "docs/ENCRYPTED_SYNC.md",
    "docs/LANGUAGE_ENGINE.md",
    "docs/PERFORMANCE.md",
    "docs/ACCESSIBILITY.md",
    "docs/ROADMAP.md",
    "docs/PROJECT_SETUP.md",
    "docs/DIAGRAMS.md",
    "docs/REFERENCES.md",
    "docs/DECISIONS/README.md",
    "docs/DECISIONS/0001-platform-boundaries.md",
    "docs/DECISIONS/0002-mandatory-encryption.md",
    "docs/DECISIONS/0003-free-product.md",
    "docs/DECISIONS/0004-small-footprint.md",
    "docs/DECISIONS/0005-local-first-language-engine.md",
    "docs/DECISIONS/0007-toolchain.md",
    "design/tokens/tokens.json",
    "design/tokens/tokens.schema.json",
    "design/motion/motion.json",
    "web/tsconfig.app.json",
    "android/app/src/main/kotlin/dev/keeltype/app/MainActivity.kt",
    "android/app/src/main/kotlin/dev/keeltype/app/ime/KeelTypeImeService.kt",
    "android/app/src/main/kotlin/dev/keeltype/app/input/FieldPolicy.kt",
    "android/app/src/main/kotlin/dev/keeltype/app/keyboard/KeyboardSurface.kt",
    "android/app/src/test/kotlin/dev/keeltype/app/input/FieldPolicyTest.kt",
    "android/app/src/main/res/xml/method.xml",
    "android/app/src/main/res/values/strings.xml",
    "android/app/src/main/res/values/styles.xml",
    "android/app/src/main/res/drawable/kt_settings_card.xml",
    "scripts/generate_design.py",
    "web/package.json",
    "web/src/main.tsx",
    "web/vite.config.ts",
    "web/playwright.config.ts",
    "web/e2e/workbench.spec.ts",
    "web/src/studio/App.tsx",
    "web/src/generated/theme.css",
    "web/src/studio/ThreeKeyScene.tsx",
    "scripts/tests/test_design_tokens.py",
    "android/settings.gradle.kts",
    "android/app/build.gradle.kts",
    "android/app/src/main/AndroidManifest.xml",
    "android/app/src/main/res/values/keeltype_colors.xml",
    "android/app/src/main/res/values/keeltype_dimensions.xml",
)
REQUIRED_SVGS = (
    "assets/keeltype-architecture.svg",
    "assets/keeltype-input-lifecycle.svg",
    "assets/keeltype-encrypted-sync.svg",
    "assets/keeltype-onboarding.svg",
)
WORKFLOW_DIR = Path(".github/workflows")
ACTION_REFERENCE = re.compile(r"^[0-9a-fA-F]{40}$")
EXTERNAL_REFERENCE = re.compile(r"^(?:https?:)?//", re.IGNORECASE)


def validate_json_files() -> list[str]:
    errors: list[str] = []
    for relative_path in CONFIG_FILES:
        path = ROOT / relative_path
        if not path.exists():
            continue
        try:
            json.loads(path.read_text(encoding="utf-8"))
        except (OSError, UnicodeError, json.JSONDecodeError) as exc:
            errors.append(f"{relative_path}: invalid JSON ({exc})")
    return errors


def validate_required_files() -> list[str]:
    return [
        f"{relative_path}: required project contract file is missing"
        for relative_path in REQUIRED_FILES + REQUIRED_SVGS
        if not (ROOT / relative_path).is_file()
    ]


def validate_product_contract() -> list[str]:
    errors: list[str] = []
    checks = {
        "README.md": (
            "free for everyone",
            "end-to-end encryption",
            "Phase 0 documentation is complete",
        ),
        "docs/PRODUCT_SPEC.md": (
            "Always free",
            "Local-first",
            "Encrypted by default",
        ),
        "docs/SECURITY_MODEL.md": (
            "Encryption is always enabled",
            "plaintext fallback",
            "independently reviewed",
        ),
        "docs/ENCRYPTED_SYNC.md": (
            "encryption is mandatory",
            "ciphertext",
            "revoked",
        ),
        "AGENTS.md": (
            "KeelType-specific rules (binding)",
            "No plaintext keystrokes",
            "encryption is not optional",
            "visual design workbench",
        ),
        "docs/GETTING_STARTED.md": (
            "Enable KeelType",
            "Select KeelType",
            "No account",
        ),
        "docs/PROJECT_MAP.md": (
            "Target root",
            "web/src/design-system/",
            "Do not add empty folders",
        ),
        "docs/DESIGN_SYSTEM.md": (
            "React + TypeScript",
            "reduced-motion",
            "Never request Google Fonts",
            "Tailwind CSS",
            "Three.js",
        ),
        "docs/DEVICE_SUPPORT.md": (
            "API 26",
            "API 37",
            "runtime capability",
        ),
    }
    for relative_path, phrases in checks.items():
        path = ROOT / relative_path
        if not path.is_file():
            continue
        try:
            content = path.read_text(encoding="utf-8")
        except (OSError, UnicodeError) as exc:
            errors.append(f"{relative_path}: cannot read contract ({exc})")
            continue
        for phrase in phrases:
            if phrase.casefold() not in content.casefold():
                errors.append(f"{relative_path}: product contract is missing {phrase!r}")
    return errors


def validate_design_generation() -> list[str]:
    result = subprocess.run(
        [sys.executable, str(ROOT / "scripts/generate_design.py"), "--check"],
        cwd=ROOT, capture_output=True, text=True, check=False,
    )
    if result.returncode == 0:
        return []
    detail = result.stderr.strip() or result.stdout.strip() or "unknown generator error"
    return [f"design token generation check failed: {detail}"]


def validate_android_resources() -> list[str]:
    errors: list[str] = []
    paths = (
        "android/app/src/main/res/values/keeltype_colors.xml",
        "android/app/src/main/res/values/keeltype_dimensions.xml",
        "android/app/src/main/res/values/styles.xml",
        "android/app/src/main/res/drawable/kt_settings_card.xml",
    )
    for relative_path in paths:
        try:
            root = ET.parse(ROOT / relative_path).getroot()
        except (OSError, ET.ParseError) as exc:
            errors.append(f"{relative_path}: invalid Android resource XML ({exc})")
            continue
        for element in root.iter():
            name = element.attrib.get("name")
            if name and relative_path.endswith(("keeltype_colors.xml", "keeltype_dimensions.xml")) and not re.fullmatch(r"[a-z][a-z0-9_]*", name):
                errors.append(f"{relative_path}: invalid Android resource name {name!r}")
    return errors




def validate_ime_registration() -> list[str]:
    errors: list[str] = []
    manifest_path = ROOT / "android/app/src/main/AndroidManifest.xml"
    android_attr = "{http://schemas.android.com/apk/res/android}"
    try:
        manifest = ET.parse(manifest_path).getroot()
    except (OSError, ET.ParseError) as exc:
        return [f"android/app/src/main/AndroidManifest.xml: invalid manifest ({exc})"]

    if any(
        permission.attrib.get(android_attr + "name") == "android.permission.INTERNET"
        for permission in manifest.findall("uses-permission")
    ):
        errors.append("Android IME must not request INTERNET for the direct-input phase")

    application = manifest.find("application")
    if application is None:
        return errors + ["Android manifest is missing application"]

    service = next(
        (
            item for item in application.findall("service")
            if item.attrib.get(android_attr + "name") == ".ime.KeelTypeImeService"
        ),
        None,
    )
    if service is None:
        return errors + ["Android manifest is missing KeelTypeImeService"]

    if service.attrib.get(android_attr + "permission") != "android.permission.BIND_INPUT_METHOD":
        errors.append("KeelTypeImeService must require BIND_INPUT_METHOD")
    if service.attrib.get(android_attr + "exported") != "true":
        errors.append("KeelTypeImeService must be exported for Android system binding")

    actions = {
        action.attrib.get(android_attr + "name")
        for action in service.findall("./intent-filter/action")
    }
    if "android.view.InputMethod" not in actions:
        errors.append("KeelTypeImeService must register android.view.InputMethod")

    metadata = next(
        (
            item for item in service.findall("meta-data")
            if item.attrib.get(android_attr + "name") == "android.view.im"
        ),
        None,
    )
    if metadata is None or metadata.attrib.get(android_attr + "resource") != "@xml/method":
        errors.append("KeelTypeImeService must reference @xml/method metadata")

    try:
        method = ET.parse(ROOT / "android/app/src/main/res/xml/method.xml").getroot()
        if local_name(method.tag) != "input-method":
            errors.append("android/app/src/main/res/xml/method.xml must define <input-method>")
    except (OSError, ET.ParseError) as exc:
        errors.append(f"android/app/src/main/res/xml/method.xml: invalid input-method XML ({exc})")

    return errors


def validate_web_style_contract() -> list[str]:
    errors: list[str] = []
    source_root = ROOT / "web/src"
    allowed = {"web/src/generated/theme.css"}
    for path in source_root.rglob("*.css"):
        relative = path.relative_to(ROOT).as_posix()
        if relative not in allowed:
            errors.append(f"{relative}: hand-written CSS is not permitted; use Tailwind utilities")
    theme = ROOT / "web/src/generated/theme.css"
    if theme.is_file():
        theme_content = theme.read_text(encoding="utf-8")
        if not theme_content.startswith('@import "tailwindcss";'):
            errors.append("web/src/generated/theme.css: must import Tailwind CSS")
        if "@theme static" not in theme_content:
            errors.append("web/src/generated/theme.css: generated theme block is required")
    config_path = ROOT / "web/vite.config.ts"
    if config_path.is_file() and "tailwindcss()" not in config_path.read_text(encoding="utf-8"):
        errors.append("web/vite.config.ts: Tailwind Vite plugin is not configured")
    return errors

def validate_action_pins() -> list[str]:
    errors: list[str] = []
    workflow_root = ROOT / WORKFLOW_DIR
    if not workflow_root.exists():
        return errors

    for path in sorted((*workflow_root.rglob("*.yml"), *workflow_root.rglob("*.yaml"))):
        try:
            lines = path.read_text(encoding="utf-8").splitlines()
        except (OSError, UnicodeError) as exc:
            errors.append(f"{path.relative_to(ROOT)}: cannot read workflow ({exc})")
            continue

        for line_number, line in enumerate(lines, start=1):
            stripped = line.strip()
            if not stripped.startswith("uses:"):
                continue
            reference = stripped.split(":", 1)[1].split("#", 1)[0].strip().strip("'").strip('"')
            if reference.startswith(("./", "docker://")):
                continue
            if "@" not in reference:
                errors.append(
                    f"{path.relative_to(ROOT)}:{line_number}: "
                    f"Action reference is not pinned: {reference}"
                )
                continue
            revision = reference.rsplit("@", 1)[1]
            if not ACTION_REFERENCE.fullmatch(revision):
                errors.append(
                    f"{path.relative_to(ROOT)}:{line_number}: "
                    f"Action must use a full 40-character commit SHA: {reference}"
                )
    return errors


def local_name(tag: str) -> str:
    return tag.rsplit("}", 1)[-1]


def validate_svg_accessibility() -> list[str]:
    errors: list[str] = []
    for relative_path in REQUIRED_SVGS:
        path = ROOT / relative_path
        if not path.is_file():
            continue
        try:
            root = ET.parse(path).getroot()
        except (OSError, ET.ParseError) as exc:
            errors.append(f"{relative_path}: invalid SVG/XML ({exc})")
            continue

        if local_name(root.tag) != "svg":
            errors.append(f"{relative_path}: root element must be <svg>")
            continue
        if root.attrib.get("role") != "img":
            errors.append(f"{relative_path}: root must declare role=\"img\"")
        if not root.attrib.get("viewBox"):
            errors.append(f"{relative_path}: responsive viewBox is required")

        labelled_by = root.attrib.get("aria-labelledby", "").split()
        ids = {element.attrib["id"] for element in root.iter() if "id" in element.attrib}
        if not labelled_by or any(identifier not in ids for identifier in labelled_by):
            errors.append(f"{relative_path}: aria-labelledby must reference existing IDs")

        elements = list(root.iter())
        if not any(local_name(element.tag) == "title" for element in elements):
            errors.append(f"{relative_path}: accessible <title> is required")
        if not any(local_name(element.tag) == "desc" for element in elements):
            errors.append(f"{relative_path}: accessible <desc> is required")

        for element in elements:
            tag = local_name(element.tag)
            if tag in {"script", "foreignObject"}:
                errors.append(f"{relative_path}: disallowed <{tag}> element")
            for attribute in ("href", "{http://www.w3.org/1999/xlink}href"):
                value = element.attrib.get(attribute, "").strip()
                if value and EXTERNAL_REFERENCE.match(value):
                    errors.append(f"{relative_path}: external SVG resource is not allowed")

    return errors


def main() -> int:
    errors: list[str] = []
    errors.extend(validate_json_files())
    errors.extend(validate_required_files())
    errors.extend(validate_product_contract())
    errors.extend(validate_design_generation())
    errors.extend(validate_android_resources())
    errors.extend(validate_ime_registration())
    errors.extend(validate_web_style_contract())
    errors.extend(validate_action_pins())
    errors.extend(validate_svg_accessibility())

    if errors:
        for error in errors:
            print(f"ERROR: {error}", file=sys.stderr)
        return 1

    print("KeelType repository contract checks passed.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
