package com.earnlnk.minedroid.setting.enums

/**
 * Override behavior for the TouchController proxy integration.
 */
enum class TouchControllerMode(val label: String) {
    /** Automatically enable TouchController proxy when a compatible mod is detected. */
    Auto("Auto"),

    /** Always enable the TouchController proxy regardless of mod detection. */
    ForceOn("Force On"),

    /** Always disable the TouchController proxy even if a compatible mod is installed. */
    ForceOff("Force Off")
}
