#!/usr/bin/env bash
# 정준영 · 2026-12-21
set -eu
: "${OUTPUT_DIR:?OUTPUT_DIR를 실행 결과 전용 경로로 지정하세요}"
: "${KOTLIN_HOME:?KOTLIN_HOME에 kotlinc의 설치 폴더를 지정하세요}"
mkdir -p "$OUTPUT_DIR"
OUTPUT_DIR="$(cd "$OUTPUT_DIR" && pwd -P)"
KOTLIN_HOME="$(cd "$KOTLIN_HOME" && pwd -P)"
cd "$(dirname "$0")"
javac --release 17 -g -d "$OUTPUT_DIR" KeyLog.java
"$KOTLIN_HOME/bin/kotlinc" -jvm-target 17 -classpath "$OUTPUT_DIR" Keys.kt -d "$OUTPUT_DIR"
classpath="$OUTPUT_DIR:$KOTLIN_HOME/lib/kotlin-stdlib.jar"
java -cp "$classpath" KeysKt
javap -classpath "$classpath" -c -p -s KeyLog KeysKt > "$OUTPUT_DIR/bytecode.txt"
if javac --release 17 -J-Duser.language=en -d "$OUTPUT_DIR" rejection/Reject.java 2>"$OUTPUT_DIR/reject-java.log"; then
    echo 'Java 쓰기 거절을 확인하지 못했습니다.' >&2
    exit 1
fi
grep -q 'Reject.java:6: error:' "$OUTPUT_DIR/reject-java.log"
if "$KOTLIN_HOME/bin/kotlinc" -jvm-target 17 -classpath "$OUTPUT_DIR" rejection/Reject.kt -d "$OUTPUT_DIR" 2>"$OUTPUT_DIR/reject-kotlin.log"; then
    echo 'Kotlin 거절을 확인하지 못했습니다.' >&2
    exit 1
fi
for line in 5 6 8 9; do
    grep -Eq "Reject.kt:$line:[0-9]+: error:" "$OUTPUT_DIR/reject-kotlin.log"
done
echo 'Java와 Kotlin의 의도한 컴파일 오류 5개 확인'
