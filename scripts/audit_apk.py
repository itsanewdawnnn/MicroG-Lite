#!/usr/bin/env python3
"""Static audit for MicroG Lite core-only APKs.

Checks:
- package name, version code, and native ABIs
- every manifest component class exists in classes*.dex
- login bridge strings and FIDO classes are present
- APK signature verifies

Usage: python scripts/audit_apk.py [apk ...]
"""

import os
import re
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
DEFAULT_APKS = sorted((ROOT / "dist").glob("*.apk"))

REQUIRED_PACKAGE = "app.revanced.android.gms"
MIN_VERSION_CODE = 255070010  # 6.1.10; must be lower for an in-place upgrade

REQUIRED_DEX_STRINGS = [
    b"window.setDgResult",
    b"getDroidGuardResult",
    b"window.setFido2SkResult",
    b"startFido2SignRequest",
    b"Lorg/microg/gms/fido/",
    b"Lcom/google/android/gms/fido/",
]
REQUIRED_CLASSES = [
    "org.microg.gms.auth.login.LoginActivity",
    "org.microg.gms.auth.login.DroidGuardHandler",
    "org.microg.gms.auth.login.FidoHandler",
    "org.microg.gms.auth.AccountContentProvider",
    "com.google.android.gms.auth.GetToken",
    "com.google.android.gms.auth.TokenActivity",
]


def find_build_tool(name):
    sdks = [os.environ.get("ANDROID_HOME"), os.environ.get("ANDROID_SDK_ROOT")]
    if os.environ.get("LOCALAPPDATA"):
        sdks.append(str(Path(os.environ["LOCALAPPDATA"]) / "Android" / "Sdk"))
    sdks.append(str(Path.home() / "Android" / "Sdk"))
    suffixes = [".exe", ".bat", ""] if os.name == "nt" else ["", ".exe", ".bat"]
    for sdk in filter(None, sdks):
        tools = Path(sdk) / "build-tools"
        if not tools.is_dir():
            continue
        versions = sorted(
            tools.iterdir(),
            key=lambda p: tuple(int(x) if x.isdigit() else 0 for x in p.name.split(".")),
            reverse=True,
        )
        for version in versions:
            for suffix in suffixes:
                candidate = version / (name + suffix)
                if candidate.is_file():
                    return str(candidate)
    return name


AAPT2 = find_build_tool("aapt2")
APKSIGNER = find_build_tool("apksigner")


def run(cmd):
    return subprocess.run(cmd, capture_output=True, text=True, encoding="utf-8", errors="replace")


def audit(apk):
    errors = []
    print(f"== {apk}")
    badging = run([AAPT2, "dump", "badging", str(apk)]).stdout
    package = re.search(r"^package: name='([^']+)'", badging, re.M)
    version_code = re.search(r"versionCode='(\d+)'", badging)
    abis = []
    for line in badging.splitlines():
        if line.startswith(("native-code:", "alt-native-code:")):
            abis.extend(re.findall(r"'([^']+)'", line))
    if not package or package.group(1) != REQUIRED_PACKAGE:
        errors.append("package name is not " + REQUIRED_PACKAGE)
    else:
        print("package:", package.group(1))
    if not version_code or int(version_code.group(1)) <= MIN_VERSION_CODE:
        errors.append(f"version code must be greater than {MIN_VERSION_CODE}")
    else:
        print("versionCode:", version_code.group(1))
    print("native-code:", " ".join(abis) if abis else "(none)")
    if not abis:
        errors.append("APK has no native ABIs")

    with zipfile.ZipFile(apk) as z:
        dex = b"".join(z.read(n) for n in z.namelist() if n.startswith("classes") and n.endswith(".dex"))
    if not dex:
        errors.append("APK has no dex")
    for value in REQUIRED_DEX_STRINGS:
        if value not in dex:
            errors.append("missing dex string: " + value.decode())
    for cls in REQUIRED_CLASSES:
        if ("L" + cls.replace(".", "/") + ";").encode() not in dex:
            errors.append("missing class: " + cls)

    xmltree = run([AAPT2, "dump", "xmltree", "--file", "AndroidManifest.xml", str(apk)]).stdout
    current_tag = None
    checked = 0
    for line in xmltree.splitlines():
        tag = re.match(r"\s*E: (activity-alias|activity|service|receiver|provider)\b", line)
        if tag:
            current_tag = tag.group(1)
            continue
        if current_tag and "android:name(0x01010003)=" in line:
            name = re.search(r'="([^"]+)"', line).group(1)
            if name.startswith("."):
                name = package.group(1) + name
            if not current_tag == "activity-alias" and (
                name.startswith("org.microg.") or name.startswith("com.google.")
            ):
                checked += 1
                if ("L" + name.replace(".", "/") + ";").encode() not in dex:
                    errors.append("manifest component missing in dex: " + name)
            current_tag = None
    print("manifest component classes checked:", checked)

    sig = run([APKSIGNER, "verify", "--print-certs", str(apk)])
    if sig.returncode != 0:
        errors.append("apksigner verify failed")
    cert = re.search(r"certificate SHA-256 digest: ([0-9a-f]+)", sig.stdout)
    if cert:
        print("signer SHA-256:", cert.group(1))
    else:
        errors.append("signer certificate not found")

    for error in errors:
        print("FAIL:", error)
    if not errors:
        print("PASS")
    return not errors


def main():
    apks = [Path(arg) for arg in sys.argv[1:]] or DEFAULT_APKS
    if not apks:
        print("No APK found. Run the release build first.")
        return 2
    ok = True
    for apk in apks:
        ok = audit(apk) and ok
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
