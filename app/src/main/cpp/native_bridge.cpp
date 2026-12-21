#include <jni.h>

extern "C"
JNIEXPORT jstring JNICALL
Java_com_torrentshopnx_android_NativeBridge_ping(JNIEnv* env, jobject /* thiz */) {
    return env->NewStringUTF("JNI bridge ready (engine not ported yet)");
}
