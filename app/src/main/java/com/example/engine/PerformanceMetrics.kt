package com.example.engine

data class PerformanceMetrics(
    val fps: Float = 0f,
    val frameTimeMs: Float = 0f,
    val droppedFrames: Int = 0,
    val memoryUsageMb: Float = 0f,
    val refreshRateHz: Float = 60f
)
