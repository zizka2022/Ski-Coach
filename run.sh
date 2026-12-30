#!/bin/bash
# Builds the PC test bench and runs one check: run.sh T6. NOBUILD=1 skips compiling. See README.md.
cd "$(dirname "$0")"; [ -d lib ] || { echo "Run tools/get_libs.sh first" >&2; exit 1; }; CP=$(ls "$PWD"/lib/*.jar | tr '\n' ':'); mkdir -p out/desk
[ -n "$NOBUILD" ] || javac -nowarn -encoding UTF-8 -d out/desk -cp "$CP" src/core/ski/*.java src/desktop/ski/*.java 2>&1 | grep -v -E '^(Picked|Note)' | head -40
C=$1; shift; EGL_PLATFORM=surfaceless java -Xmx3g -cp "out/desk:$CP" ski.$C "$@" 2>&1 | grep -v Picked
