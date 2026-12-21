package com.torrentshopnx.android

/** JNI smoke-test bridge. Protocol functions will be added after the engine port. */
object NativeBridge {
    init { System.loadLibrary("tsnx_android") }
    external fun ping(): String
}
