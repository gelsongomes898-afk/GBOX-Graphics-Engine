
package com.gbox.graphicsengine

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.os.Build
import org.json.JSONObject

class MainActivity : Activity() {

    private val purple = Color.rgb(174, 92, 255)
    private val backgroundColor = Color.rgb(10, 10, 15)

    private val options = linkedMapOf(
        "Gray Sky" to false,
        "Fog Reduction" to true,
        "Shadow Reduction" to true,
        "Low Texture Quality" to true,
        "Grass Reduction" to true,
        "Anti-Aliasing Control" to false,
        "Low Render Distance" to true,
        "Low Effects" to true,
        "Disable BillboardGuis" to false,
        "Disable SurfaceGuis" to false,
        "Disable Accessories" to false,
        "Simplify Lighting" to false,
        "Smooth Walls" to false,
        "Smooth Floor" to false
    )

    private lateinit var status: TextView
    private lateinit var shizukuStatus: TextView
    private lateinit var fpsStatus: TextView
    private lateinit var resolutionStatus: TextView
    private lateinit var shizukuBridge: ShizukuBridge

    private var selectedFps = 60
    private var selectedResolution = "Original"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        shizukuBridge = ShizukuBridge { message ->
            runOnUiThread {
                shizukuStatus.text = message
            }
        }

        buildInterface()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(backgroundColor)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "GBOX GRAPHICS ENGINE"
            textSize = 25f
            setTextColor(purple)
            gravity = Gravity.CENTER
        }
        content.addView(title)

        val subtitle = TextView(this).apply {
            text = "BETA 0.3 • ROBLOX FLAGS ENGINE"
            textSize = 12f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, 8, 0, 24)
        }
        content.addView(subtitle)

        status = TextView(this).apply {
            text = "ENGINE READY"
            textSize = 13f
            setTextColor(Color.GREEN)
            setPadding(0, 12, 0, 20)
        }
        content.addView(status)

        addSection(content, "SHIZUKU BRIDGE")

        shizukuStatus = addInfo(
            content,
            shizukuBridge.getStatus()
        )

        addButton(content, "AUTORIZAR SHIZUKU") {
            shizukuBridge.requestAccess()
        }

        addButton(content, "VERIFICAR CONEXÃO") {
            shizukuStatus.text = shizukuBridge.getStatus()
        }

        addSection(content, "LINUX ENVIRONMENT")

        addInfo(
            content,
            "Sistema hospedeiro: Android ${Build.VERSION.RELEASE}"
        )

        addInfo(
            content,
            "Arquitetura: ${Build.SUPPORTED_ABIS.joinToString()}"
        )

        addInfo(
            content,
            "Linux Desktop: ambiente ainda não instalado"
        )

        addSection(content, "GRAPHICS PROFILES")

        listOf("LOW", "ULTRA LOW", "EXTREME").forEach { profile ->
            addButton(content, profile) {
                applyProfile(profile)
            }
        }

        addSection(content, "INDIVIDUAL GRAPHICS OPTIONS")

        options.forEach { (name, enabled) ->
            val check = Switch(this).apply {
                text = name
                isChecked = enabled
                textSize = 15f
                setTextColor(Color.WHITE)
                buttonTintList =
                    android.content.res.ColorStateList.valueOf(purple)
                setPadding(0, 10, 0, 10)

                setOnCheckedChangeListener { _, checked ->
                    options[name] = checked
                    status.text =
                        "$name: ${if (checked) "SELECTED" else "DISABLED"}"
                    status.setTextColor(purple)
                }
            }

            content.addView(check)
        }

        addInfo(
            content,
            "As opções gráficas são experimentais. " +
            "Nem todas possuem uma flag pública correspondente."
        )

        addSection(content, "ROBLOX FLAGS")

        addButton(content, "APLICAR CONFIGURAÇÕES") {
            applyCurrentFlags()
        }

        addButton(content, "VER ARQUIVO GRAVADO") {
            runFlagsAction("Lendo arquivo...") {
                RobloxFlagsManager.readFlags()
            }
        }

        addButton(content, "RESTAURAR BACKUP / REMOVER") {
            runFlagsAction("Restaurando configurações...") {
                RobloxFlagsManager.restoreFlags()
            }
        }

        addInfo(
            content,
            "A verificação confirma a gravação do arquivo. " +
            "Não confirma que o Roblox carregou as flags."
        )

        addSection(content, "FPS OPTIONS")

        fpsStatus = addInfo(
            content,
            "Alvo selecionado: $selectedFps FPS"
        )

        val fpsValues = listOf(
            60, 90, 120, 144, 165, 180, 200, 240
        )

        fpsValues.chunked(4).forEach { group ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
            }

            group.forEach { fps ->
                val button = Button(this).apply {
                    text = "$fps FPS"
                    setTextColor(Color.WHITE)
                    setBackgroundColor(Color.rgb(65, 30, 100))

                    setOnClickListener {
                        selectedFps = fps
                        fpsStatus.text =
                            "Alvo selecionado: $selectedFps FPS"
                        status.text =
                            "Alvo selecionado. FPS real não confirmado."
                    }
                }

                row.addView(
                    button,
                    LinearLayout.LayoutParams(
                        0,
                        LinearLayout.LayoutParams.WRAP_CONTENT,
                        1f
                    )
                )
            }

            content.addView(row)
        }

        addInfo(
            content,
            "Selecionar um alvo não desbloqueia FPS no Roblox. " +
            "O limite real depende do jogo, do Android e da tela."
        )

        addSection(content, "RENDER RESOLUTION")

        resolutionStatus = addInfo(
            content,
            "Alvo selecionado: $selectedResolution"
        )

        listOf("540 x 360", "720 x 480", "Original").forEach { value ->
            addButton(content, value) {
                selectedResolution = value
                resolutionStatus.text =
                    "Alvo selecionado: $selectedResolution"
                status.text =
                    "Resolução escolhida. Roblox ainda não alterado."
            }
        }

        addInfo(
            content,
            "A resolução física do celular não será modificada. " +
            "O Roblox Android não oferece controle universal " +
            "de resolução interna por este aplicativo."
        )

        addSection(content, "FPS MONITOR")

        addInfo(
            content,
            "Taxa física da tela: ${getRefreshRate()} Hz"
        )

        addInfo(
            content,
            "FPS REAL DO ROBLOX: AGUARDANDO CONEXÃO"
        )

        addInfo(
            content,
            "LEITURA DE FPS: INDISPONÍVEL"
        )

        addInfo(
            content,
            "O GBOX ainda não possui uma fonte de leitura " +
            "do FPS real do Roblox."
        )

        addSection(content, "ROBLOX")

        addButton(content, "ABRIR ROBLOX") {
            val intent = packageManager
                .getLaunchIntentForPackage("com.roblox.client")

            if (intent != null) {
                startActivity(intent)
            } else {
                status.text = "ROBLOX NÃO ENCONTRADO"
            }
        }

        addInfo(
            content,
            "GBOX não transforma o cliente Android em cliente PC/Linux."
        )

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun applyCurrentFlags() {
        if (!shizukuBridge.isRunning()) {
            status.text = "INICIE O SHIZUKU PRIMEIRO"
            return
        }

        if (!shizukuBridge.hasPermission()) {
            shizukuBridge.requestAccess()
            status.text = "AUTORIZE O GBOX NO SHIZUKU"
            return
        }

        val flags = JSONObject()

        flags.put("DFIntTaskSchedulerTargetFps", selectedFps)
        flags.put("FFlagDebugDisplayFPS", true)

        if (options["Gray Sky"] == true) {
            flags.put("FFlagDebugSkyGray", true)
        }

        if (options["Grass Reduction"] == true) {
            flags.put("FIntFRMMinGrassDistance", 0)
            flags.put("FIntFRMMaxGrassDistance", 0)
        }

        if (options["Shadow Reduction"] == true) {
            flags.put("FIntRenderShadowIntensity", 0)
        }

        if (options["Low Texture Quality"] == true) {
            flags.put("DFFlagTextureQualityOverrideEnabled", true)
            flags.put("DFIntTextureQualityOverride", 0)
        }

        runFlagsAction("Gravando configurações...") {
            RobloxFlagsManager.applyFlags(flags)
        }
    }

    private fun runFlagsAction(
        loadingMessage: String,
        action: () -> RobloxFlagsManager.Result
    ) {
        status.text = loadingMessage
        status.setTextColor(purple)

        Thread {
            val result = try {
                action()
            } catch (e: Exception) {
                RobloxFlagsManager.Result(
                    false,
                    "Erro: ${e.message}"
                )
            }

            runOnUiThread {
                status.text = result.message
                status.setTextColor(
                    if (result.success) Color.GREEN else Color.RED
                )

                val message = if (result.output.isNotBlank()) {
                    result.output.take(1000)
                } else {
                    result.message
                }

                Toast.makeText(
                    this,
                    message,
                    Toast.LENGTH_LONG
                ).show()

                shizukuStatus.text = shizukuBridge.getStatus()
            }
        }.start()
    }

    private fun addSection(
        parent: LinearLayout,
        name: String
    ) {
        val label = TextView(this).apply {
            text = name
            textSize = 17f
            setTextColor(purple)
            setPadding(0, 24, 0, 12)
        }

        parent.addView(label)
    }

    private fun addInfo(
        parent: LinearLayout,
        message: String
    ): TextView {
        val view = TextView(this).apply {
            text = message
            textSize = 14f
            setTextColor(Color.WHITE)
            setPadding(0, 10, 0, 12)
        }

        parent.addView(view)
        return view
    }

    private fun addButton(
        parent: LinearLayout,
        label: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = label
            setTextColor(Color.WHITE)
            setBackgroundColor(Color.rgb(65, 30, 100))
            setOnClickListener { action() }
        }

        parent.addView(button)
    }

    private fun applyProfile(profile: String) {
        when (profile) {
            "LOW" -> options.keys.forEach {
                options[it] = false
            }

            "ULTRA LOW", "EXTREME" -> options.keys.forEach {
                options[it] = true
            }
        }

        buildInterface()
        status.text = "PROFILE $profile SELECTED"
    }

    private fun getRefreshRate(): Int {
        return try {
            if (Build.VERSION.SDK_INT >= 30) {
                display?.refreshRate?.toInt() ?: 60
            } else {
                @Suppress("DEPRECATION")
                windowManager.defaultDisplay.refreshRate.toInt()
            }
        } catch (_: Exception) {
            60
        }
    }

    override fun onDestroy() {
        if (::shizukuBridge.isInitialized) {
            shizukuBridge.close()
        }

        super.onDestroy()
    }
}
