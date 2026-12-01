package org.frknkrc44.hma_oss.zygote.hook

/** Apply the UID visibility policy only to scoped, same-user application queries. */
internal object UidPermissionVisibility {
    inline fun shouldDeny(
        callerUid: Int,
        targetUid: Int?,
        enabled: Boolean,
        revision: Int,
        hasVisiblePackages: () -> Boolean,
        hasScopedCaller: () -> Boolean,
    ): Boolean {
        if (!enabled || revision != 3 || targetUid == null ||
            callerUid % 100000 !in 10000..19999 || targetUid % 100000 !in 10000..19999 ||
            callerUid == targetUid || callerUid / 100000 != targetUid / 100000) return false
        return !hasVisiblePackages() && hasScopedCaller()
    }
}
