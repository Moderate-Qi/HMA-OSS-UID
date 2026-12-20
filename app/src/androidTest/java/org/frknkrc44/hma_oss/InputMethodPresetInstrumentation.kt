package org.frknkrc44.hma_oss

import android.app.Activity
import android.app.Instrumentation
import android.content.pm.ApplicationInfo
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodInfo
import icu.nullptr.hidemyapplist.common.InputMethodSelection
import icu.nullptr.hidemyapplist.common.JsonConfig
import icu.nullptr.hidemyapplist.common.settings_presets.InputMethodPreset
import java.io.File

class InputMethodPresetInstrumentation : Instrumentation() {
    override fun onCreate(arguments: Bundle?) { super.onCreate(arguments); start() }
    override fun onStart() {
        val result = Bundle()
        try {
            fun keyboard(pkg: String, cls: String, system: Boolean): InputMethodInfo =
                InputMethodInfo(pkg, cls, pkg, null).apply {
                    serviceInfo.applicationInfo.flags = if (system) ApplicationInfo.FLAG_SYSTEM else 0
                }
            val system = keyboard("org.test.system", "org.test.system.Keyboard", true)
            val third = keyboard("org.test.third", "org.test.third.Keyboard", false)
            val otherService = keyboard("org.test.third", "org.test.third.Other", false)
            val list = listOf(third, system, otherService)
            check(InputMethodSelection.choose(list, null, third.id)?.component == system.component)
            check(InputMethodSelection.choose(list, third.id, system.id)?.component == third.component)
            check(InputMethodSelection.choose(list, otherService.id, system.id)?.component == otherService.component)
            check(InputMethodSelection.choose(list, "org.missing/.Ime", system.id) == null)
            check(InputMethodSelection.choose(listOf(third), null, third.id) == null)
            val preset = InputMethodPreset().settingsKVPairs
            check(preset.first { it.name == Settings.Secure.DEFAULT_INPUT_METHOD }.connectToHook)
            check(preset.first { it.name == Settings.Secure.ENABLED_INPUT_METHODS }.connectToHook)
            check(preset.none { it.name == Settings.Secure.TTS_DEFAULT_SYNTH })
            val configFile = File(targetContext.filesDir, "test-import.json")
            val config = JsonConfig.parse(configFile.readText(Charsets.UTF_8))
            check(config.scope.size == 167)
            check(config.scope.values.all { it.applySettingsPresets.containsAll(setOf("accessibility", "dev_options", "input_method")) })
            config.inputMethodPresetComponent = system.id
            val restored = JsonConfig.parse(config.toString())
            check(restored.inputMethodPresetComponent == system.id && restored.scope.size == config.scope.size)
            result.putString("result", "PASS: installed/system/manual/missing IMEs; component identity; three presets; 167-app JSON import and round-trip")
            finish(Activity.RESULT_OK, result)
        } catch (t: Throwable) {
            result.putString("error", t.stackTraceToString())
            finish(Activity.RESULT_CANCELED, result)
        }
    }
}
