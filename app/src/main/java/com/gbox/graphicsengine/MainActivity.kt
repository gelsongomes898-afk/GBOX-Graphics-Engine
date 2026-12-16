
package com.gbox.graphicsengine

import android.app.Activity
import android.os.Bundle
import android.os.Build
import android.graphics.Color
import android.view.Gravity
import android.widget.*
import android.content.pm.PackageManager
import android.os.Debug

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
            "BETA 0.5 • LINUX DESKTOP ENGINE",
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

        // GRAPHICS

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

        // MEMORY

        addSection(content, "DESEMPENHO")

        fpsStatus = makeText(
            "Consultando memória...",
            14f,
            Color.WHITE
        )
        content.addView(fpsStatus)

        addButton(content, "ATUALIZAR MEMÓRIA") {
            updateMemory()
        }

        // LINUX

        addSection(content, "LINUX DESKTOP ENGINE")

        linuxStatus = makeText(
            "Consultando ambiente...",
            13f,
            Color.WHITE
        )
        content.addView(linuxStatus)

        addButton(content, "INICIALIZAR LINUX") {
            initializeLinux()
        }

        addButton(content, "ATUALIZAR LINUX") {
            updateLinux()
        }

        // ROBLOX

        addSection(content, "ROBLOX")

        addButton(content, "VERIFICAR ROBLOX") {
            checkRoblox()
        }

        addButton(content, "ABRIR ROBLOX") {
            openRoblox()
        }

        val note = makeText(
            "O GBOX identifica o kernel Linux do Android " +
            "e prepara a estrutura para um ambiente Linux. " +
            "A instalação de uma distribuição Linux ainda " +
            "é uma etapa separada. Os modos Massinha salvam " +
            "preferências, mas ainda não modificam diretamente " +
            "os gráficos internos do Roblox. A taxa da tela " +
            "não representa o FPS do jogo.",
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

    // LINUX

    private fun updateLinux() {
        val result = LinuxDesktopEngine.inspect(this)

        linuxStatus.text = """
            SISTEMA: Android sobre Linux
            Arquitetura: ${result.architecture}
            Android: ${result.androidVersion}
            Kernel: ${result.kernel}
            RootFS: ${if (result.rootfsAvailable) "ENCONTRADO" else "NÃO INSTALADO"}
            Desktop: ${if (result.desktopAvailable) "ENCONTRADO" else "NÃO INSTALADO"}
            Estado: ${result.environment}
        """.trimIndent()

        status.text = "LINUX INSPECIONADO"
        status.setTextColor(Color.GREEN)
    }

    private fun initializeLinux() {
        val success = LinuxDesktopEngine.initialize(this)

        if (success) {
            status.text = "ESTRUTURA LINUX PREPARADA"
            status.setTextColor(Color.GREEN)
        } else {
            status.text = "ERRO AO PREPARAR LINUX"
            status.setTextColor(Color.RED)
        }

        updateLinux()
    }

    // MEMORY

    private fun updateMemory() {
        val memoryInfo = Debug.MemoryInfo()

        Debug.getMemoryInfo(memoryInfo)

        val totalPss = memoryInfo.getTotalPss()
        val privateDirty = memoryInfo.getTotalPrivateDirty()

        fpsStatus.text =
            "Memória PSS do GBOX: ${totalPss / 1024} MB\n" +
            "Memória privada: ${privateDirty / 1024} MB\n" +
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

    // INTERFACE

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
