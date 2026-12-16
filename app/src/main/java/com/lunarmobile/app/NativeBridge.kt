package com.lunarmobile.app

object NativeBridge {

    init {
        System.loadLibrary("lunar_core")
    }

    external fun getVersionsJson(): String
}