package com.example.effect

import com.example.model.EffectType

class EffectRegistry {

    private val effects: Map<EffectType, EdgeLightingEffect> = mapOf(
        EffectType.NEON to NeonEffect(),
        EffectType.RAINBOW to RainbowEffect(),
        EffectType.AURORA to AuroraEffect(),
        EffectType.PLASMA to PlasmaEffect(),
        EffectType.FIRE to FireEffect(),
        EffectType.OCEAN to OceanEffect(),
        EffectType.PULSE to PulseEffect(),
        EffectType.BREATHING to BreathingEffect(),
        EffectType.WAVE to WaveEffect(),
        EffectType.RUNNING_LIGHT to RunningLightEffect(),
        EffectType.GRADIENT_FLOW to GradientFlowEffect(),
        EffectType.COMET to CometEffect(),
        EffectType.SPARK to SparkEffect(),
        EffectType.SPECTRUM to SpectrumEffect()
    )

    fun getEffect(type: EffectType): EdgeLightingEffect {
        return effects[type] ?: effects[EffectType.NEON]!!
    }

    fun getAllEffects(): List<EdgeLightingEffect> {
        return EffectType.entries.map { getEffect(it) }
    }
}
