package com.example.itantra

import ai.onnxruntime.OrtEnvironment

class OrtTest {
    fun test() {
        val environment = OrtEnvironment.getEnvironment()
        android.util.Log.d(
            "OrtTest",
            "ONNX Runtime loaded successfully: $environment"
        )
    }
}