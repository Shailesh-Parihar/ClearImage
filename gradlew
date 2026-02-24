#!/bin/sh
#
# Gradle start up script for UN*X
#
APP_HOME="$( cd "${APP_HOME:-./}" && pwd -P )" || exit
APP_NAME="Gradle"
APP_BASE_NAME="${0##*/}"
DEFAULT_JVM_OPTS='"-Xmx64m" "-Xms64m"'
MAX_FD=maximum
warn () { echo "$*"; } >&2
die () { echo; echo "$*"; echo; exit 1; } >&2
if ! command -v java >/dev/null 2>&1; then die "ERROR: JAVA_HOME is not set and no 'java' command could be found"; fi
JAVA_EXE=java
exec "$JAVA_EXE" -classpath "$APP_HOME/gradle/wrapper/gradle-wrapper.jar" \
  org.gradle.wrapper.GradleWrapperMain "$@"
