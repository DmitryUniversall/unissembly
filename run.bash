#!/usr/bin/env bash
set -e

if [[ -f gradlew ]]; then
    bash gradlew -q installDist
else
    gradle -q installDist
fi
exec build/install/unissembly/bin/unissembly "$@"
