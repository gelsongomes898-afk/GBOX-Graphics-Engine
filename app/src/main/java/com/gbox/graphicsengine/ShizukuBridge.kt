
package com.gbox.graphicsengine

import android.content.pm.PackageManager
import rikka.shizuku.Shizuku

class ShizukuBridge(
    private val onStatusChanged: (String) -> Unit
) {

    companion object {
        private const val REQUEST_CODE = 7401
    }

    private val permissionListener =
        Shizuku.OnRequestPermissionResultListener {
                requestCode, grantResult ->

            if (requestCode == REQUEST_CODE) {
                if (grantResult == PackageManager.PERMISSION_GRANTED) {
                    onStatusChanged("SHIZUKU AUTORIZADO")
                } else {
                    onStatusChanged("PERMISSÃO NEGADA")
                }
            }
        }

    init {
        Shizuku.addRequestPermissionResultListener(
            permissionListener
        )
    }

    fun isRunning(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (e: Exception) {
            false
        }
    }

    fun hasPermission(): Boolean {
        return try {
            isRunning() &&
                !Shizuku.isPreV11() &&
                Shizuku.checkSelfPermission() ==
                PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    fun requestAccess() {
        if (!isRunning()) {
            onStatusChanged("INICIE O SHIZUKU")
            return
        }

        if (hasPermission()) {
            onStatusChanged("SHIZUKU JÁ AUTORIZADO")
            return
        }

        try {
            Shizuku.requestPermission(REQUEST_CODE)
            onStatusChanged("AGUARDANDO AUTORIZAÇÃO")
        } catch (e: Exception) {
            onStatusChanged("ERRO: ${e.message}")
        }
    }

    fun getStatus(): String {
        if (!isRunning()) return "DESCONECTADO"
        if (!hasPermission()) return "SEM AUTORIZAÇÃO"

        return try {
            when (Shizuku.getUid()) {
                0 -> "CONECTADO - ROOT"
                2000 -> "CONECTADO - ADB/SHELL"
                else -> "CONECTADO - UID ${Shizuku.getUid()}"
            }
        } catch (e: Exception) {
            "CONECTADO"
        }
    }

    fun close() {
        Shizuku.removeRequestPermissionResultListener(
            permissionListener
        )
    }
}
