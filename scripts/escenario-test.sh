#!/bin/bash
# Solo datos ficticios en educagestion_test. Sin secretos en argumentos ni archivos.
set -euo pipefail
EDUGESTION_REPO="$(cd "$(dirname "$0")/.." && pwd)"
export JAVA8_HOME="${JAVA8_HOME:-/Library/Java/JavaVirtualMachines/zulu-8.jdk/Contents/Home}"
export JAVA_HOME="$JAVA8_HOME"
export GLASSFISH_HOME="${GLASSFISH_HOME:-$HOME/tools/edugestion/glassfish-4.1.1/glassfish4/glassfish}"
EDUGESTION_JDBC="${EDUGESTION_JDBC_JAR:-$HOME/tools/edugestion/jdbc/mysql-connector-j/26.10.0/mysql-connector-j-26.10.0.jar}"
EDUGESTION_PDF="${EDUGESTION_PDF_JAR:-$HOME/tools/edugestion/pdf/openpdf/1.3.43/openpdf-1.3.43.jar}"
cd "$EDUGESTION_REPO"
ant -f build-vscode.xml -Dmysql.connector.jar="$EDUGESTION_JDBC" -Dpdf.jar="$EDUGESTION_PDF" portal-classes
exec "$JAVA_HOME/bin/java" -Dedugestion.config="$HOME/.config/edugestion/database-test.properties" -cp ".dev-build/identity-classes:.dev-build/identity-test:$EDUGESTION_JDBC:$EDUGESTION_PDF" Institucional.EscenarioInstitucional
