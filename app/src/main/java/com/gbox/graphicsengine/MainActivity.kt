
package com.gbox.graphicsengine

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.graphics.Color
import android.view.Gravity
import android.widget.*

class MainActivity : Activity() {

    private val purple = Color.rgb(174, 92, 255)
    private val bg = Color.rgb(10, 10, 15)

    private val prefs by lazy {
        getSharedPreferences("gbox_settings", MODE_PRIVATE)
    }

    private lateinit var status: TextView
    private lateinit var massinhaStatus: TextView
    private lateinit var monitorStatus: TextView
    private lateinit var linuxStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        updateMonitor()
    }

    private fun buildInterface() {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(24, 28, 24, 24)
            setBackgroundColor(bg)
        }

        val scroll = ScrollView(this)

        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        val title = TextView(this).apply {
            text = "GBOX GRAPHICS ENGINE"
            textSize = 25f
            gravity = Gravity.CENTER
            setTextColor(purple)
        }
        content.addView(title)

        val subtitle = TextView(this).apply {
            text = "BETA 0.3 • LINUX ENVIRONMENT"
            textSize = 12f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 24)
        }
        content.addView(subtitle)

        status = makeText(
            "GBOX ENGINE READY",
            14f,
            Color.GREEN
        )
        content.addView(status)

        // GRAFICO MASSINHA

        addSection(content, "GRAFICO MASSINHA")

        massinhaStatus = makeText(
            "Nível salvo: ${prefs.getInt("massinha", 85)}%",
            15f,
            Color.WHITE
        )
        content.addView(massinhaStatus)

        addButton(content, "MASSINHA 85%") {
            saveMassinha(85)
        }

        addButton(content, "MASSINHA 100%") {
            saveMassinha(100)
        }

        // MONITOR VIRTUAL

        addSection(content, "MONITOR VIRTUAL")

        monitorStatus = makeText(
            "Consultando tela...",
            15f,
            Color.WHITE
        )
        content.addView(monitorStatus)

        addButton(content, "ATUALIZAR MONITOR") {
            updateMonitor()
        }

        // ROBLOX

        addSection(content, "ROBLOX")

        addButton(content, "ABRIR ROBLOX") {
            openRoblox()
        }

        // LINUX ENVIRONMENT

        addSection(content, "LINUX ENVIRONMENT")

        linuxStatus = makeText(
            LinuxEnvironment.getSystemInfo(),
            13f,
            Color.WHITE
        )
        content.addView(linuxStatus)

        addButton(content, "ATUALIZAR LINUX") {
            linuxStatus.text =
                LinuxEnvironment.getSystemInfo()

            status.text = "AMBIENTE LINUX VERIFICADO"
            status.setTextColor(Color.GREEN)
        }

        // INFORMATION

        val note = makeText(
            "O Gráfico Massinha salva o nível escolhido. " +
            "O monitor informa as taxas reais suportadas " +
            "pela tela. O ambiente Linux identifica o kernel " +
            "utilizado pelo Android. Essas informações não " +
            "transformam o Android em uma distribuição Linux.",
            12f,
            Color.LTGRAY
        )

        note.setPadding(0, 24, 0, 12)
        content.addView(note)

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    private fun saveMassinha(level: Int) {
        prefs.edit()
            .putInt("massinha", level)
            .apply()

        massinhaStatus.text =
            "Nível salvo: ${level}%"

        status.text =
            "MASSINHA ${level}% SELECIONADA"

        status.setTextColor(purple)
    }

    private fun updateMonitor() {
        val display = windowManager.defaultDisplay
        val current = display.refreshRate

        val modes = display.supportedModes

        val maximum = modes.maxByOrNull {
            it.refreshRate
        }

        val maxHz = maximum?.refreshRate ?: current

        val available = modes
            .map { it.refreshRate.toInt() }
            .distinct()
            .sorted()
            .joinToString(" / ")

        monitorStatus.text =
            "Taxa atual: ${current.toInt()} Hz\n" +
            "Maior taxa suportada: ${maxHz.toInt()} Hz\n" +
            "Modos disponíveis: $available Hz"

        status.text = "MONITOR ATUALIZADO"
        status.setTextColor(Color.GREEN)
    }

    private fun openRoblox() {
        val intent = packageManager
            .getLaunchIntentForPackage("com.roblox.client")

        if (intent != null) {
            startActivity(intent)

            status.text = "ABRINDO ROBLOX"
            status.setTextColor(purple)

        } else {
            status.text = "ROBLOX NÃO ENCONTRADO"
            status.setTextColor(Color.RED)
        }
    }

    private fun addSection(
        parent: LinearLayout,
        name: String
    ) {
        val label = TextView(this).apply {
            text = name
            textSize = 17f
            setTextColor(purple)
            setPadding(0, 25, 0, 12)
        }

        parent.addView(label)
    }

    private fun makeText(
        value: String,
        size: Float,
        color: Int
    ): TextView {
        return TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            setPadding(0, 12, 0, 16)
        }
    }

    private fun addButton(
        parent: LinearLayout,
        name: String,
        action: () -> Unit
    ) {
        val button = Button(this).apply {
            text = name
            textSize = 14f
            setTextColor(Color.WHITE)
            setBackgroundColor(
                Color.rgb(65, 30, 100)
            )
            setOnClickListener {
                action()
            }
        }

        parent.addView(button)
    }
}

// LINUX ENVIRONMENT

object LinuxEnvironment {

    fun getSystemInfo(): String {
        return """
            Sistema: Android sobre Linux
            Kernel: ${System.getProperty("os.version") ?: "Desconhecido"}
            Arquitetura: ${System.getProperty("os.arch") ?: "Desconhecida"}
            Fabricante: ${Build.MANUFACTURER}
            Dispositivo: ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE}
            Kernel Linux: ${isLinuxKernel()}
        """.trimIndent()
    }

    fun isLinuxKernel(): Boolean {
        return System.getProperty("os.name")
            ?.contains("Linux", ignoreCase = true) == true
    }
}
