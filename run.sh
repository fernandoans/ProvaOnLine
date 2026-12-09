#!/usr/bin/env bash
# Executa o ProvaOnLine a partir do jar gerado por ./build.sh.
#
# O programa lê opcao.sim e o banco SIMPMP.db da pasta atual; por isso este
# script sempre entra na raiz do projeto antes de iniciar.
set -euo pipefail

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$DIR"

JAR="out/artifacts/ProvaOnLine_jar/ProvaOnLine.jar"
JAVA="${JAVA_HOME:+$JAVA_HOME/bin/}java"

if [ ! -f "$JAR" ]; then
    echo "Jar não encontrado. Execute ./build.sh primeiro." >&2
    exit 1
fi

exec "$JAVA" -jar "$JAR" "$@"
