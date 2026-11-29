#!/usr/bin/env bash
# Run once from the repo root: creates the folder skeleton.
set -e
mkdir -p src/ems/model src/ems/service src/ems/storage src/ems/gui data docs/screenshots
touch data/.gitkeep docs/screenshots/.gitkeep
echo "Skeleton created."
