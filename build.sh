#!/usr/bin/env bash
# Compila o ProvaOnLine e gera o jar executável (fat jar) em
# out/artifacts/ProvaOnLine_jar/ProvaOnLine.jar.
#
# Requisitos: JDK 21 ou superior no PATH (ou defina JAVA_HOME).
set -euo pipefail

DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
cd "$DIR"

JAVAC="${JAVA_HOME:+$JAVA_HOME/bin/}javac"
JAR="${JAVA_HOME:+$JAVA_HOME/bin/}jar"

if ! command -v "$JAVAC" >/dev/null 2>&1; then
    echo "javac não encontrado. Instale o JDK 21+ ou defina JAVA_HOME." >&2
    exit 1
fi

echo "==> Limpando saída anterior"
rm -rf build
mkdir -p build/classes build/libs

echo "==> Compilando fontes (Java 21)"
find src -name '*.java' -print0 | xargs -0 "$JAVAC" \
    --release 21 -encoding UTF-8 \
    -cp "libs/*" \
    -d build/classes

echo "==> Copiando recursos (imagens e configuração padrão)"
mkdir -p build/classes/jprova
cp -R src/jprova/imagens build/classes/jprova/
if [ -f opcao.sim ]; then
    cp opcao.sim build/classes/opcao.sim
fi

echo "==> Extraindo bibliotecas para o fat jar"
for lib in libs/*.jar; do
    [ -e "$lib" ] || continue
    if command -v unzip >/dev/null 2>&1; then
        unzip -q -o "$lib" -d build/libs
    else
        (cd build/libs && "$JAR" xf "$DIR/$lib")
    fi
done
# Assinaturas e descritores de módulo de jars externos não valem no fat jar.
rm -rf build/libs/META-INF/*.SF build/libs/META-INF/*.DSA \
       build/libs/META-INF/*.RSA build/libs/module-info.class

cat > build/MANIFEST.MF <<'EOF'
Manifest-Version: 1.0
Main-Class: jprova.Inicial
EOF

echo "==> Empacotando ProvaOnLine.jar"
mkdir -p out/artifacts/ProvaOnLine_jar
"$JAR" cfm out/artifacts/ProvaOnLine_jar/ProvaOnLine.jar build/MANIFEST.MF \
    -C build/classes . -C build/libs .

echo "==> Pronto: out/artifacts/ProvaOnLine_jar/ProvaOnLine.jar"
