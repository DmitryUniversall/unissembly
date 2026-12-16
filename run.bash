#!/usr/bin/env bash
set -eu

project_dir=$(CDPATH= cd -- "$(dirname -- "$0")" && pwd)
if [[ -z ${JAVA_HOME:-} && -x /usr/lib/jvm/java-17-openjdk/bin/java ]]; then
    export JAVA_HOME=/usr/lib/jvm/java-17-openjdk
fi

if [[ -f "$project_dir/gradlew" && -f "$project_dir/gradle/wrapper/gradle-wrapper.jar" ]]; then
    gradle=(bash "$project_dir/gradlew")
else
    gradle=("${GRADLE_HOME:+$GRADLE_HOME/bin/}gradle")
fi

"${gradle[@]}" -p "$project_dir" -q --console=plain installDist
if [[ ${1:-} == assemble ]]; then
    shift
fi
exec "$project_dir/build/install/unissembly/bin/unissembly" "$@"
