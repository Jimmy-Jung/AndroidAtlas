// 정준영 · 2026-12-21
#include "bounds.h"
#include <jni.h>

static jint measure(JNIEnv *env, jobject, jfloatArray input, jfloatArray output) {
    if (!input || !output || env->GetArrayLength(output) != 4) return 2;
    const jsize n = env->GetArrayLength(input);
    float box[4];
    if (!n) return atlas_bounds(nullptr, 0, box);
    jfloat *points = env->GetFloatArrayElements(input, nullptr);
    if (!points) return 2; // 대기 중인 예외가 있으면 JVM으로 전달합니다.
    const int32_t status = atlas_bounds(points, static_cast<size_t>(n), box);
    env->ReleaseFloatArrayElements(input, points, JNI_ABORT);
    if (status == 0) env->SetFloatArrayRegion(output, 0, 4, box);
    return status;
}

extern "C" JNIEXPORT jint JNICALL JNI_OnLoad(JavaVM *vm, void *) {
    JNIEnv *env = nullptr;
    if (vm->GetEnv(reinterpret_cast<void **>(&env), JNI_VERSION_1_6) != JNI_OK)
        return JNI_ERR;
    jclass cls = env->FindClass("org/androidatlas/bounds/Ink");
    if (!cls) return JNI_ERR;
    JNINativeMethod methods[] = {
        {const_cast<char *>("measure"), const_cast<char *>("([F[F)I"),
         reinterpret_cast<void *>(measure)}
    };
    const jint status = env->RegisterNatives(cls, methods, 1);
    env->DeleteLocalRef(cls);
    return status == JNI_OK ? JNI_VERSION_1_6 : JNI_ERR;
}
