#!/bin/sh
# Ejecutar únicamente desde una terminal local, después de identity-classes.
set -eu
: "${JAVA8_HOME:?Configura JAVA8_HOME con el JDK 8}"
: "${EDUGESTION_JDBC_JAR:?Configura la ruta externa del controlador}"
if [ "$#" -ne 2 ]; then echo 'Uso: sh scripts/setup-identidad.sh /ruta/privada/al/ca.pem --inspect | --initialize-approved'; exit 1; fi
exec "$JAVA8_HOME/bin/java" -cp ".dev-build/identity-classes:$EDUGESTION_JDBC_JAR" Institucional.SetupLocal db/migrations/V001__identidad.sql "$@"
