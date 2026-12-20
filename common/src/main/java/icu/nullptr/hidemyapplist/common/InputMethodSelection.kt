package icu.nullptr.hidemyapplist.common

import android.content.ComponentName
import android.content.pm.ApplicationInfo
import android.view.inputmethod.InputMethodInfo

/** Select only an installed input-method service, using its full component identity. */
object InputMethodSelection {
    fun choose(methods: List<InputMethodInfo>, selected: String?, current: String?): InputMethodInfo? {
        if (!selected.isNullOrBlank()) {
            val component = ComponentName.unflattenFromString(selected) ?: return null
            return methods.firstOrNull { it.component == component }
        }
        val system = methods.filter {
            it.serviceInfo.applicationInfo.flags and
                (ApplicationInfo.FLAG_SYSTEM or ApplicationInfo.FLAG_UPDATED_SYSTEM_APP) != 0
        }
        val currentComponent = current?.let(ComponentName::unflattenFromString)
        return system.firstOrNull { it.component == currentComponent } ?: system.sortedBy { it.id }.firstOrNull()
    }
}
