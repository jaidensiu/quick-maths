#include <jni.h>

#include "quickmaths_audio.h"

extern "C" JNIEXPORT jint JNICALL
Java_com_jaidensiu_quickmaths_data_audio_AndroidSfxBindings_nativeInitialize(
    JNIEnv*, jobject
) {
    return qm_audio_initialize();
}

extern "C" JNIEXPORT jint JNICALL
Java_com_jaidensiu_quickmaths_data_audio_AndroidSfxBindings_nativeSend(
    JNIEnv*, jobject, jint command, jfloat value
) {
    return qm_audio_send(command, value);
}
