
package com.gbox.graphicsengine

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.graphics.Color
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Debug
import java.io.BufferedReader
import java.io.FileReader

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
    private lateinit var fpsStatus: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        buildInterface()
        updateMonitor()
        updateLinux()
        updateMemory()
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

        val subtitle = makeText(
            "BETA 0.4 • GRAPHICS & LINUX ENGINE",
            12f,
            Color.LTGRAY
        )
        subtitle.gravity = Gravity.CENTER
        content.addView(subtitle)

        status = makeText(
            "GBOX ENGINE READY",
            14f,
            Color.GREEN
        )
        content.addView(status)

        // GRAPHICS ENGINE

        addSection(content, "GRAFICO MASSINHA")

        massinhaStatus = makeText(
            "Modo: ${getMassinhaName()}",
            15f,
            Color.WHITE
        )
        content.addView(massinhaStatus)

        addButton(content, "MASSINHA LEVE") {
            saveMassinha(1)
        }

        addButton(content, "MASSINHA MÉDIO") {
            saveMassinha(2)
        }

        addButton(content, "MASSINHA EXTREMO") {
            saveMassinha(3)
        }

        // MONITOR

        addSection(content, "MONITOR")

        monitorStatus = makeText(
            "Consultando tela...",
            15f,
            Color.WHITE
        )
        content.addView(monitorStatus)

        addButton(content, "ATUALIZAR MONITOR") {
            updateMonitor()
        }

        // FPS / MEMORY

        addSection(content, "DESEMPENHO")

        fpsStatus = makeText(
            "Memória em uso: consultando...",
            14f,
            Color.WHITE
        )
        content.addView(fpsStatus)

        addButton(content, "ATUALIZAR MEMÓRIA") {
            updateMemory()
        }

        // LINUX

        addSection(content, "LINUX ENVIRONMENT")

        linuxStatus = makeText(
            "Identificando kernel Linux...",
            13f,
            Color.WHITE
        )
        content.addView(linuxStatus)

        addButton(content, "ATUALIZAR LINUX") {
            updateLinux()
        }

        // ROBLOX

        addSection(content, "ROBLOX")

        addButton(content, "ABRIR ROBLOX") {
            openRoblox()
        }

        addButton(content, "VERIFICAR ROBLOX") {
            checkRoblox()
        }

        val note = makeText(
            "O GBOX identifica o kernel Linux utilizado pelo Android, " +
            "salva os modos gráficos e consulta informações reais " +
            "do dispositivo. Os modos Massinha ainda não modificam " +
            "diretamente os gráficos internos do Roblox. " +
            "A taxa da tela não representa o FPS do jogo.",
            12f,
            Color.LTGRAY
        )

        note.setPadding(0, 24, 0, 12)
        content.addView(note)

        scroll.addView(content)
        root.addView(scroll)
        setContentView(root)
    }

    // MASSINHA

    private fun saveMassinha(level: Int) {
        prefs.edit()
            .putInt("massinha", level)
            .apply()

        massinhaStatus.text =
            "Modo: ${getMassinhaName()}"

        status.text =
            "MODO ${getMassinhaName()} SALVO"

        status.setTextColor(purple)
    }

    private fun getMassinhaName(): String {
        return when (prefs.getInt("massinha", 1)) {
            1 -> "LEVE"
            2 -> "MÉDIO"
            3 -> "EXTREMO"
            else -> "LEVE"
        }
    }

    // MONITOR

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

    // LINUX ENVIRONMENT

    private fun updateLinux() {
        val kernel = System.getProperty("os.version")
            ?: "Desconhecido"

        val architecture = System.getProperty("os.arch")
            ?: "Desconhecida"

        val linux = kernel != "Desconhecido"

        linuxStatus.text = """
            Sistema: Android sobre Linux
            Kernel: $kernel
            Arquitetura: $architecture
            Fabricante: ${Build.MANUFACTURER}
            Modelo: ${Build.MODEL}
            Android: ${Build.VERSION.RELEASE}
            Kernel Linux: ${if (linux) "IDENTIFICADO" else "NÃO CONFIRMADO"}
        """.trimIndent()

        status.text = "LINUX VERIFICADO"
        status.setTextColor(Color.GREEN)
    }

    // MEMORY

    private fun updateMemory() {
        val memory = Debug.getMemoryInfo(
            Debug.MemoryInfo()
        )

        fpsStatus.text =
            "Memória PSS do GBOX: ${memory.totalPss / 1024} MB\n" +
            "Memória privada: ${memory.totalPrivateDirty / 1024} MB\n" +
            "FPS: não medido nesta versão"

        status.text = "MEMÓRIA ATUALIZADA"
        status.setTextColor(Color.GREEN)
    }

    // ROBLOX

    private fun checkRoblox() {
        val installed = try {
            packageManager.getPackageInfo(
                "com.roblox.client",
                0
            )
            true
        } catch (e: PackageManager.NameNotFoundException) {
            false
        }

        if (installed) {
            status.text = "ROBLOX ENCONTRADO"
            status.setTextColor(Color.GREEN)
        } else {
            status.text = "ROBLOX NÃO ENCONTRADO"
            status.setTextColor(Color.RED)
        }
    }

    private fun openRoblox() {
        val intent = packageManager
            .getLaunchIntentForPackage("com.roblox.client")

        if (intent != null) {
            startActivity(intent)
            status.text = "ABRINDO ROBLOX"
            status.setTextColor(purple)
        } else {
            status.text = "ROBLOX INDISPONÍVEL"
            status.setTextColor(Color.RED)
        }
    }

    // UI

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
