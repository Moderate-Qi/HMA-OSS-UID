package icu.nullptr.hidemyapplist.common.settings_presets

import android.provider.Settings
import icu.nullptr.hidemyapplist.common.Constants

class InputMethodPreset : BasePreset(NAME) {
    companion object {
        const val NAME = "input_method"
    }

    override val settingsKVPairs = listOf(
        ReplacementItem(
            Settings.Secure.DEFAULT_INPUT_METHOD,
            null,
            Constants.SETTINGS_SECURE,
            connectToHook = true,
        ),
        ReplacementItem(
            Settings.Secure.ENABLED_INPUT_METHODS,
            null,
            Constants.SETTINGS_SECURE,
            connectToHook = true,
        )
    )
}
