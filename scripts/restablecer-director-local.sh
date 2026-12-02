#!/bin/sh
# Solo ejecutar después de autorización explícita del propietario.
set -eu
umask 077
if [ "$#" -ne 1 ] || [ "$1" != "--apply" ]; then
    echo 'Uso tras autorización: sh scripts/restablecer-director-local.sh --apply'
    exit 1
fi
: "${JAVA8_HOME:?Configura JAVA8_HOME con el JDK 8}"
: "${EDUGESTION_JDBC_JAR:?Configura el JAR externo verificado}"
repo=$(CDPATH= cd -- "$(dirname -- "$0")/.." && pwd)
classes=$(mktemp -d "${TMPDIR:-/private/tmp/}edugestion-director-reset.XXXXXX")
"$JAVA8_HOME/bin/javac" -source 8 -target 8 -encoding UTF-8 -cp "$repo/.dev-build/identity-classes" -d "$classes" "$repo/scripts/java/Institucional/ResetDirectorLocal.java"
exec "$JAVA8_HOME/bin/java" -cp "$classes:$repo/.dev-build/identity-classes:$EDUGESTION_JDBC_JAR" Institucional.ResetDirectorLocal --apply
