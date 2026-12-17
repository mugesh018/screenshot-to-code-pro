#!/usr/bin/env bash
set -euo pipefail
required=(README.md backend/pom.xml backend/src/main/java/com/screenshot2code/ScreenshotToCodeApplication.java frontend/package.json frontend/src/main.jsx docs/PROJECT_REPORT.md assets/demo-screenshot.svg)
for f in "${required[@]}"; do test -f "$f" || { echo "Missing: $f"; exit 1; }; done
echo "Structure check passed: ${#required[@]} required files present."
