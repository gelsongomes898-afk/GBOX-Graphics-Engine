
package com.gbox.graphicsengine

import android.content.Context
import android.os.Build
import java.io.File

object LinuxDesktopEngine {

    data class LinuxStatus(
        val architecture: String,
        val androidVersion: String,
        val kernel: String,
        val desktopAvailable: Boolean,
        val rootfsAvailable: Boolean,
        val environment: String
    )

    fun inspect(context: Context): LinuxStatus {
        val rootfs = File(
            context.filesDir,
            "linux/rootfs"
        )

        val architecture = Build.SUPPORTED_ABIS
            .joinToString(", ")

        val desktop = File(
            context.filesDir,
            "linux/rootfs/usr/bin"
        ).exists()

        return LinuxStatus(
            architecture = architecture,
            androidVersion = Build.VERSION.RELEASE,
            kernel = System.getProperty("os.version")
                ?: "Unknown",
            desktopAvailable = desktop,
            rootfsAvailable = rootfs.exists(),
            environment = if (rootfs.exists()) {
                "ROOTFS ENCONTRADO"
            } else {
                "AMBIENTE NÃO INSTALADO"
            }
        )
    }

    fun initialize(context: Context): Boolean {
        val linuxDirectory = File(
            context.filesDir,
            "linux"
        )

        val rootfs = File(
            linuxDirectory,
            "rootfs"
        )

        return try {
            linuxDirectory.mkdirs()
            rootfs.mkdirs()
        } catch (e: Exception) {
            false
        }
    }
}
