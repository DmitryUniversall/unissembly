#!/usr/bin/env bash
set -e

mkdir -p result
gradle=gradle
[[ -f gradlew ]] && gradle="bash gradlew"

$gradle -q installDist
build/install/unissembly/bin/unissembly "$@"
