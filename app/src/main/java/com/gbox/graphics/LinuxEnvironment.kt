
package com.gbox.graphics

import android.os.Build

object LinuxEnvironment {

    fun getSystemInfo(): Map<String, String> {
        return mapOf(
            "Kernel" to System.getProperty("os.version").orEmpty(),
            "Architecture" to System.getProperty("os.arch").orEmpty(),
            "Android" to Build.VERSION.RELEASE,
            "Device" to Build.MODEL,
            "LinuxKernel" to "true"
        )
    }

    fun isLinuxKernel(): Boolean {
        return System.getProperty("os.name")
            ?.contains("Linux", ignoreCase = true) == true ||
            System.getProperty("os.version") != null
    }
}
