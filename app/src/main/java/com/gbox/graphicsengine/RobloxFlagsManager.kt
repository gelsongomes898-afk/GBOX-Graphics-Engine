
package com.gbox.graphicsengine

import android.content.pm.PackageManager
import android.util.Base64
import org.json.JSONObject
import rikka.shizuku.Shizuku
import rikka.shizuku.ShizukuRemoteProcess
import java.lang.reflect.InvocationTargetException

object RobloxFlagsManager {

    private const val REQUEST_CODE = 7401

    private const val FLAGS_PATH =
        "/data/local/tmp/ClientAppSettings.json"

    private const val BACKUP_PATH =
        "/data/local/tmp/gbox_ClientAppSettings.backup"

    data class Result(
        val success: Boolean,
        val message: String,
        val output: String = ""
    )

    fun isShizukuConnected(): Boolean {
        return try {
            Shizuku.pingBinder()
        } catch (e: Exception) {
            false
        }
    }

    fun hasPermission(): Boolean {
        return try {
            isShizukuConnected() &&
                !Shizuku.isPreV11() &&
                Shizuku.checkSelfPermission() ==
                PackageManager.PERMISSION_GRANTED
        } catch (e: Exception) {
            false
        }
    }

    fun requestPermission() {
        if (isShizukuConnected() && !hasPermission()) {
            try {
                Shizuku.requestPermission(REQUEST_CODE)
            } catch (_: Exception) {
                // A tela principal informa o estado da autorização.
            }
        }
    }

    fun applyFlags(flags: JSONObject): Result {
        if (!hasPermission()) {
            return Result(false, "Shizuku sem autorização.")
        }

        return try {
            val json = flags.toString(2)

            val encoded = Base64.encodeToString(
                json.toByteArray(Charsets.UTF_8),
                Base64.NO_WRAP
            )

            val command = """
                TARGET="$FLAGS_PATH"
                BACKUP="$BACKUP_PATH"
                TEMP="/data/local/tmp/gbox_flags_temp"

                if [ -f "${'$'}TARGET" ] && [ ! -f "${'$'}BACKUP" ]; then
                    cp "${'$'}TARGET" "${'$'}BACKUP" || exit 10
                fi

                printf '%s' '$encoded' | base64 -d > "${'$'}TEMP" || exit 11

                chmod 0644 "${'$'}TEMP" || exit 12
                mv "${'$'}TEMP" "${'$'}TARGET" || exit 13

                if [ -f "${'$'}TARGET" ]; then
                    echo "GBOX_FILE_OK"
                    cat "${'$'}TARGET"
                else
                    echo "GBOX_FILE_ERROR"
                    exit 14
                fi
            """.trimIndent()

            val result = runShell(command)

            if (result.success &&
                result.output.contains("GBOX_FILE_OK")
            ) {
                Result(
                    true,
                    "Arquivo gravado e verificado. Isso não confirma que o Roblox carregou as configurações.",
                    result.output
                )
            } else {
                Result(
                    false,
                    "Não foi possível confirmar a gravação.",
                    result.output
                )
            }

        } catch (e: Exception) {
            Result(
                false,
                "Erro ao aplicar: ${e.javaClass.simpleName}: ${e.message}"
            )
        }
    }

    fun readFlags(): Result {
        if (!hasPermission()) {
            return Result(false, "Shizuku sem autorização.")
        }

        return runShell(
            """
                if [ -f "$FLAGS_PATH" ]; then
                    echo "GBOX_FILE_FOUND"
                    cat "$FLAGS_PATH"
                else
                    echo "GBOX_FILE_NOT_FOUND"
                fi
            """.trimIndent()
        )
    }

    fun restoreFlags(): Result {
        if (!hasPermission()) {
            return Result(false, "Shizuku sem autorização.")
        }

        return runShell(
            """
                if [ -f "$BACKUP_PATH" ]; then
                    cp "$BACKUP_PATH" "$FLAGS_PATH" || exit 20
                    rm "$BACKUP_PATH"
                    echo "GBOX_BACKUP_RESTORED"
                else
                    rm -f "$FLAGS_PATH"
                    echo "GBOX_FILE_REMOVED"
                fi
            """.trimIndent()
        )
    }

    private fun runShell(command: String): Result {
        if (!isShizukuConnected() || !hasPermission()) {
            return Result(
                false,
                "Shizuku indisponível ou sem permissão."
            )
        }

        var process: ShizukuRemoteProcess? = null

        return try {
            val method = Shizuku::class.java.getDeclaredMethod(
                "newProcess",
                Array<String>::class.java,
                Array<String>::class.java,
                String::class.java
            )

            // newProcess é privado na API atual.
            method.isAccessible = true

            process = method.invoke(
                null,
                arrayOf("sh", "-c", command),
                null,
                null
            ) as ShizukuRemoteProcess

            val output = process.inputStream
                .bufferedReader()
                .use { it.readText() }

            val error = process.errorStream
                .bufferedReader()
                .use { it.readText() }

            val exitCode = process.waitFor()

            val combined = buildString {
                append(output)

                if (error.isNotBlank()) {
                    append("\n")
                    append(error)
                }
            }

            Result(
                exitCode == 0,
                if (exitCode == 0) {
                    "Comando executado."
                } else {
                    "Falha no comando. Código: $exitCode"
                },
                combined
            )

        } catch (e: InvocationTargetException) {
            val cause = e.targetException ?: e

            Result(
                false,
                "Erro interno do Shizuku: ${cause.javaClass.simpleName}: ${cause.message}"
            )

        } catch (e: Exception) {
            Result(
                false,
                "Falha na comunicação com Shizuku: ${e.javaClass.simpleName}: ${e.message}"
            )

        } finally {
            try {
                process?.destroy()
            } catch (_: Exception) {
                // O processo pode já ter terminado.
            }
        }
    }
}
