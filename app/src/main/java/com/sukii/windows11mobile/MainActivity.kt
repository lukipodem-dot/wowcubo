package com.sukii.windows11mobile

import android.app.*
import android.os.Bundle
import android.content.*
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.*
import android.widget.*
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo
import kotlin.math.max

class MainActivity : Activity() {
    private lateinit var root: FrameLayout
    private lateinit var desktop: LinearLayout
    private lateinit var startPanel: LinearLayout
    private lateinit var appGrid: GridLayout
    private var startVisible = false
    private var allApps = listOf<ResolveInfo>()
    private val blue = Color.rgb(37, 99, 235)
    private val ink = Color.rgb(28, 42, 61)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(18, 35, 57)
        window.navigationBarColor = Color.rgb(15, 27, 43)
        window.decorView.systemUiVisibility = 0
        loadApps()
        buildDesktop()
    }

    private fun loadApps() {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        allApps = packageManager.queryIntentActivities(intent, PackageManager.MATCH_ALL)
            .sortedBy { it.loadLabel(packageManager).toString().lowercase() }
    }

    private fun bg(color: Int, radius: Float): GradientDrawable =
        GradientDrawable().apply { setColor(color); cornerRadius = radius }

    private fun label(text: String, size: Float, color: Int = Color.WHITE, bold: Boolean = false): TextView =
        TextView(this).apply {
            this.text = text; textSize = size; setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
            gravity = Gravity.CENTER_VERTICAL
        }

    private fun buildDesktop() {
        root = FrameLayout(this)
        root.background = GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            intArrayOf(Color.rgb(19, 65, 112), Color.rgb(30, 115, 164), Color.rgb(11, 38, 76))
        )
        desktop = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 24, 18, 16)
        }
        val shortcuts = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        addShortcut(shortcuts, "🗑️", "Lixeira") { showInternalWindow("Lixeira", "Sua lixeira está vazia.") }
        addShortcut(shortcuts, "📁", "Arquivos") { openFiles() }
        addShortcut(shortcuts, "⚙️", "Configurações") { openSystemSettings() }
        desktop.addView(shortcuts, LinearLayout.LayoutParams(-2, 0, 1f))

        val taskbar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(10, 8, 10, 8)
            background = bg(Color.argb(235, 235, 243, 252), 28f)
        }
        val start = TextView(this).apply {
            text = "⊞"; textSize = 30f; setTextColor(Color.rgb(0, 100, 210))
            gravity = Gravity.CENTER; setPadding(10, 0, 10, 0)
            setOnClickListener { toggleStart() }
        }
        taskbar.addView(start, LinearLayout.LayoutParams(54, 48))
        val search = TextView(this).apply {
            text = "  🔎  Pesquisar"; textSize = 14f; setTextColor(ink)
            background = bg(Color.WHITE, 24f); gravity = Gravity.CENTER_VERTICAL
            setPadding(12, 0, 12, 0); setOnClickListener { toggleStart() }
        }
        taskbar.addView(search, LinearLayout.LayoutParams(0, 42, 1f))
        val apps = TextView(this).apply {
            text = "▦"; textSize = 24f; setTextColor(ink); gravity = Gravity.CENTER
            setOnClickListener { toggleStart() }
        }
        taskbar.addView(apps, LinearLayout.LayoutParams(48, 48))
        val clock = TextView(this).apply {
            text = "Wi-Fi  🔋"; textSize = 11f; setTextColor(ink); gravity = Gravity.CENTER
            setPadding(6, 0, 6, 0)
        }
        taskbar.addView(clock, LinearLayout.LayoutParams(-2, 48))
        desktop.addView(taskbar, LinearLayout.LayoutParams(-1, -2))
        root.addView(desktop)

        startPanel = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(18, 18, 18, 18)
            background = bg(Color.argb(248, 242, 247, 253), 26f)
            visibility = View.GONE
        }
        val heading = label("Iniciar", 22f, ink, true)
        startPanel.addView(heading)
        val sub = label("Aplicativos instalados", 13f, Color.DKGRAY)
        startPanel.addView(sub)
        val scroll = ScrollView(this)
        appGrid = GridLayout(this).apply { columnCount = 4; useDefaultMargins = true }
        scroll.addView(appGrid)
        startPanel.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))
        val close = Button(this).apply {
            text = "Fechar"; setOnClickListener { toggleStart(false) }
        }
        startPanel.addView(close)
        val lp = FrameLayout.LayoutParams(-1, (resources.displayMetrics.heightPixels * .66f).toInt(), Gravity.BOTTOM)
        lp.setMargins(12, 0, 12, 78)
        root.addView(startPanel, lp)
        populateApps()
        setContentView(root)
    }

    private fun addShortcut(parent: LinearLayout, emoji: String, title: String, action: () -> Unit) {
        val item = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
            setPadding(8, 8, 8, 12); setOnClickListener { action() }
        }
        item.addView(label(emoji, 30f))
        item.addView(label(title, 12f))
        parent.addView(item, LinearLayout.LayoutParams(86, 92))
    }

    private fun populateApps() {
        appGrid.removeAllViews()
        allApps.forEach { info ->
            val item = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL; gravity = Gravity.CENTER
                setPadding(4, 10, 4, 10)
                setOnClickListener { launchApp(info) }
            }
            val icon = ImageView(this).apply {
                setImageDrawable(info.loadIcon(packageManager))
                scaleType = ImageView.ScaleType.FIT_CENTER
            }
            item.addView(icon, LinearLayout.LayoutParams(42, 42))
            val name = TextView(this).apply {
                text = info.loadLabel(packageManager).toString()
                textSize = 10f; setTextColor(ink); gravity = Gravity.CENTER
                maxLines = 2
            }
            item.addView(name, LinearLayout.LayoutParams(-1, 38))
            appGrid.addView(item, GridLayout.LayoutParams().apply {
                width = 0; height = -2; columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
            })
        }
    }

    private fun launchApp(info: ResolveInfo) {
        try {
            val i = packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
            if (i != null) startActivity(i)
            else Toast.makeText(this, "Não foi possível abrir este aplicativo.", Toast.LENGTH_SHORT).show()
        } catch (_: Exception) {
            Toast.makeText(this, "Este aplicativo não pode ser iniciado.", Toast.LENGTH_SHORT).show()
        }
        toggleStart(false)
    }

    private fun toggleStart(force: Boolean? = null) {
        startVisible = force ?: !startVisible
        startPanel.visibility = if (startVisible) View.VISIBLE else View.GONE
    }

    private fun showInternalWindow(title: String, message: String) {
        val card = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL; setPadding(18, 12, 18, 18)
            background = bg(Color.rgb(246, 249, 253), 18f)
            elevation = 18f
        }
        val top = LinearLayout(this).apply { gravity = Gravity.CENTER_VERTICAL }
        val heading = label(title, 17f, ink, true)
        top.addView(heading, LinearLayout.LayoutParams(0, 48, 1f))
        val x = TextView(this).apply {
            text = "✕"; textSize = 20f; setTextColor(ink); gravity = Gravity.CENTER
            setOnClickListener { root.removeView(card) }
        }
        top.addView(x, LinearLayout.LayoutParams(42, 48))
        card.addView(top)
        card.addView(label(message, 14f, ink))
        val lp = FrameLayout.LayoutParams((resources.displayMetrics.widthPixels * .86f).toInt(), 190, Gravity.CENTER)
        root.addView(card, lp)
        card.setOnTouchListener(object : View.OnTouchListener {
            var dx = 0f; var dy = 0f
            override fun onTouch(v: View, e: MotionEvent): Boolean {
                if (e.action == MotionEvent.ACTION_DOWN) { dx = v.x - e.rawX; dy = v.y - e.rawY; return true }
                if (e.action == MotionEvent.ACTION_MOVE) { v.x = e.rawX + dx; v.y = e.rawY + dy; return true }
                return true
            }
        })
    }

    private fun openFiles() {
        try { startActivity(Intent(Intent.ACTION_GET_CONTENT).setType("*/*").addCategory(Intent.CATEGORY_OPENABLE)) }
        catch (_: Exception) { showInternalWindow("Arquivos", "O seletor de arquivos não está disponível.") }
    }

    private fun openSystemSettings() {
        try { startActivity(Intent(android.provider.Settings.ACTION_SETTINGS)) }
        catch (_: Exception) { showInternalWindow("Configurações", "Abra as configurações do Android pelo sistema.") }
    }

    override fun onBackPressed() {
        if (startVisible) toggleStart(false) else super.onBackPressed()
    }
}
