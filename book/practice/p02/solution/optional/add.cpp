// JunyoungJung · 2026-12-17
#include <jni.h>

extern "C" JNIEXPORT jlong JNICALL
Java_org_androidatlas_calculator_NativeAdd_add(JNIEnv*, jobject, jlong left, jlong right) {
    // 화면에서 각 피연산자는 0부터 999999999까지다.
    return left + right;
}
