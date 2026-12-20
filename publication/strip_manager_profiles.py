"""Create an unsigned manager APK without obsolete dex optimization profiles.

Sign and align the resulting APK before packaging it into the module.
"""
from pathlib import Path
import argparse
import zipfile

parser = argparse.ArgumentParser()
parser.add_argument("input", type=Path)
parser.add_argument("output", type=Path)
args = parser.parse_args()
excluded = {"assets/dexopt/baseline.prof", "assets/dexopt/baseline.profm"}

with zipfile.ZipFile(args.input) as source, zipfile.ZipFile(args.output, "x") as target:
    target.comment = source.comment
    for entry in source.infolist():
        if entry.filename in excluded:
            continue
        if entry.filename.startswith("META-INF/") and entry.filename.upper().endswith(
            (".RSA", ".DSA", ".EC", ".SF")
        ):
            continue
        target.writestr(entry, source.read(entry))
