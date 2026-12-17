
package com.lunarmobile.app

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.text.Editable
import android.text.TextWatcher
import android.widget.*

class MainActivity : Activity() {

    private val bg = Color.rgb(16, 18, 24)
    private val panel = Color.rgb(27, 30, 39)
    private val accent = Color.rgb(55, 125, 220)
    private val white = Color.WHITE
    private val muted = Color.rgb(165, 170, 182)

    private var selectedVersion = "1.21.11"
    private var versions = listOf("1.21.11", "1.8.9", "1.9")

    private var searchQuery = ""
    private var selectedCategory = "All"
    private var selectedFilter = "All"
    private var sortMode = "Default"

    private lateinit var content: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ModRegistry.load(this)
        showHome()
    }

    private fun rounded(color: Int): GradientDrawable =
        GradientDrawable().apply {
            setColor(color)
            cornerRadius = 14f
        }

    private fun text(
        value: String,
        size: Float,
        color: Int,
        bold: Boolean = false
    ): TextView =
        TextView(this).apply {
            text = value
            textSize = size
            setTextColor(color)
            if (bold) setTypeface(null, Typeface.BOLD)
        }

    private fun button(
        label: String,
        color: Int = panel,
        action: () -> Unit
    ): TextView =
        text(label, 14f, white, true).apply {
            gravity = Gravity.CENTER
            background = rounded(color)
            setPadding(14, 15, 14, 15)
            setOnClickListener { action() }
        }

    private fun space(height: Int) {
        content.addView(View(this), LinearLayout.LayoutParams(1, height))
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun setupScreen(title: String) {
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(bg)
        }

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(18, 18, 18, 18)
            setBackgroundColor(Color.rgb(21, 23, 30))
        }

        header.addView(button("‹ BACK") { showHome() })

        header.addView(
            text(title, 19f, white, true).apply {
                setPadding(18, 0, 0, 0)
            }
        )

        root.addView(header)

        val scroll = ScrollView(this)

        content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(20, 20, 20, 24)
        }

        scroll.addView(content)
        root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f))

        setContentView(root)
    }

    private fun showHome() {
        setupScreen("LUNAR MOBILE")

        content.addView(
            text("Welcome to Lunar Client", 25f, white, true)
        )

        content.addView(
            text("Your Minecraft experience starts here.", 14f, muted)
        )

        space(28)

        content.addView(text("SELECTED VERSION", 13f, muted, true))
        content.addView(text(selectedVersion, 24f, white, true))

        space(14)

        content.addView(
            button("SELECT VERSION", accent) {
                showVersions()
            }
        )

        space(12)

        content.addView(
            button("PLAY", Color.rgb(40, 145, 95)) {
                showMessage("Minecraft engine is not connected yet.")
            }
        )

        space(28)

        content.addView(text("CLIENT", 17f, white, true))
        space(12)

        val options = listOf(
            "Mods" to { showMods() },
            "Accounts" to {
                showMessage("Accounts screen is coming next.")
            },
            "HUD Editor" to { showHudEditor() },
            "Settings" to {
                showMessage("Settings screen is coming next.")
            },
            "Performance" to {
                showMessage("Performance screen is coming next.")
            }
        )

        options.forEach { (name, action) ->
            content.addView(
                button(name, panel, action),
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = 10
                }
            )
        }

        space(20)

        content.addView(
            text("LUNAR MOBILE • DEVELOPMENT BUILD 0.1.0", 11f, muted)
        )
    }

    // Temporary local version list for the first UI test.
    // Rust integration will be added after the first successful build.
    private fun loadRustVersions(): List<String> {
        return versions
    }

    private fun showVersions() {
        versions = loadRustVersions()
        setupScreen("VERSION SELECTOR")

        content.addView(
            text("Minecraft Versions", 24f, white, true)
        )

        space(12)

        versions.forEach { version ->
            content.addView(
                button(
                    if (version == selectedVersion) "✓ Minecraft $version"
                    else "Minecraft $version",
                    if (version == selectedVersion) accent else panel
                ) {
                    selectedVersion = version
                    showVersions()
                },
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = 12
                }
            )
        }

        space(20)

        content.addView(
            button("CONFIRM VERSION", Color.rgb(40, 145, 95)) {
                showHome()
                showMessage("Selected $selectedVersion")
            }
        )
    }

    private fun showHudEditor() {
        setupScreen("HUD EDITOR")

        content.addView(
            text("HUD Elements", 25f, white, true)
        )

        content.addView(
            text(
                "Customize the visibility, position and size of your HUD elements.",
                13f,
                muted
            )
        )

        space(18)

        HudSettings.getAll(this).forEach { state ->
            val element = state.element

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = rounded(panel)
                setPadding(15, 14, 15, 14)
            }

            val titleRow = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
            }

            titleRow.addView(
                text(element.name, 17f, white, true),
                LinearLayout.LayoutParams(0, -2, 1f)
            )

            val visibility = Switch(this).apply {
                isChecked = state.visible
                setOnCheckedChangeListener { _, checked ->
                    HudSettings.setVisible(
                        this@MainActivity,
                        element.id,
                        checked
                    )
                }
            }

            titleRow.addView(visibility)
            card.addView(titleRow)

            card.addView(
                text(element.description, 12f, muted).apply {
                    setPadding(0, 5, 0, 12)
                }
            )

            card.addView(text("POSITION X", 12f, muted, true))

            val xValue = text(
                "${(state.x * 100).toInt()}%",
                13f,
                white
            )

            card.addView(xValue)

            val xSlider = SeekBar(this).apply {
                max = 100
                progress = (state.x * 100).toInt()

                setOnSeekBarChangeListener(
                    object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(
                            seekBar: SeekBar?,
                            progress: Int,
                            fromUser: Boolean
                        ) {
                            xValue.text = "$progress%"

                            if (fromUser) {
                                val current = HudSettings.getElement(
                                    this@MainActivity,
                                    element.id
                                ) ?: return

                                HudSettings.savePosition(
                                    this@MainActivity,
                                    element.id,
                                    progress / 100f,
                                    current.y
                                )
                            }
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                    }
                )
            }

            card.addView(xSlider)

            card.addView(text("POSITION Y", 12f, muted, true))

            val yValue = text(
                "${(state.y * 100).toInt()}%",
                13f,
                white
            )

            card.addView(yValue)

            val ySlider = SeekBar(this).apply {
                max = 100
                progress = (state.y * 100).toInt()

                setOnSeekBarChangeListener(
                    object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(
                            seekBar: SeekBar?,
                            progress: Int,
                            fromUser: Boolean
                        ) {
                            yValue.text = "$progress%"

                            if (fromUser) {
                                val current = HudSettings.getElement(
                                    this@MainActivity,
                                    element.id
                                ) ?: return

                                HudSettings.savePosition(
                                    this@MainActivity,
                                    element.id,
                                    current.x,
                                    progress / 100f
                                )
                            }
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                    }
                )
            }

            card.addView(ySlider)

            card.addView(text("SIZE", 12f, muted, true))

            val scaleValue = text(
                "${(state.scale * 100).toInt()}%",
                13f,
                white
            )

            card.addView(scaleValue)

            val scaleSlider = SeekBar(this).apply {
                max = 150
                progress = ((state.scale - 0.5f) * 100).toInt()

                setOnSeekBarChangeListener(
                    object : SeekBar.OnSeekBarChangeListener {
                        override fun onProgressChanged(
                            seekBar: SeekBar?,
                            progress: Int,
                            fromUser: Boolean
                        ) {
                            val scale = 0.5f + progress / 100f
                            scaleValue.text = "${(scale * 100).toInt()}%"

                            if (fromUser) {
                                HudSettings.saveScale(
                                    this@MainActivity,
                                    element.id,
                                    scale
                                )
                            }
                        }

                        override fun onStartTrackingTouch(seekBar: SeekBar?) {}
                        override fun onStopTrackingTouch(seekBar: SeekBar?) {}
                    }
                )
            }

            card.addView(scaleSlider)

            card.addView(
                button("RESET ELEMENT", Color.rgb(65, 68, 78)) {
                    HudSettings.resetElement(this, element.id)
                    showHudEditor()
                }
            )

            content.addView(
                card,
                LinearLayout.LayoutParams(-1, -2).apply {
                    bottomMargin = 12
                }
            )
        }

        space(8)

        content.addView(
            button("RESET ALL HUD ELEMENTS", Color.rgb(150, 65, 65)) {
                HudSettings.resetAll(this)
                showHudEditor()
                showMessage("HUD settings reset.")
            }
        )

        space(12)

        content.addView(
            text(
                "Settings are saved automatically. Minecraft HUD rendering is not connected yet.",
                12f,
                muted
            )
        )
    }

    private fun showModSettings(modId: String) {
        val mod = ModRegistry.mods.firstOrNull { it.id == modId }

        if (mod == null) {
            showMessage("Mod not found.")
            return
        }

        setupScreen("MOD SETTINGS")

        content.addView(text(mod.name, 25f, white, true))
        space(10)
        content.addView(text(mod.description, 14f, muted))
        space(14)
        content.addView(text("Category: ${mod.category}", 13f, accent))
        space(20)

        val enabledSwitch = Switch(this).apply {
            text = "Enabled"
            setTextColor(white)
            isChecked = mod.enabled
            setOnCheckedChangeListener { _, checked ->
                ModRegistry.setEnabled(this@MainActivity, mod.id, checked)
                showMessage(if (checked) "Mod enabled." else "Mod disabled.")
            }
        }

        content.addView(enabledSwitch)
        space(18)

        content.addView(
            button("BACK TO MODS") {
                showMods()
            }
        )

        space(12)

        content.addView(
            text(
                "Individual configuration options are not available for this mod yet.",
                12f,
                muted
            )
        )
    }

    private fun showMods() {
        setupScreen("MODS")

        val allMods = ModRegistry.mods
        val categories = listOf("All") + ModRegistry.getCategories()

        content.addView(text("Mod Menu", 25f, white, true))

        content.addView(
            text(
                "${allMods.size} mods • ${allMods.count { it.enabled }} enabled",
                13f,
                muted
            )
        )

        space(16)

        val search = EditText(this).apply {
            hint = "Search mods..."
            setHintTextColor(muted)
            setTextColor(white)
            textSize = 15f
            setSingleLine(true)
            setPadding(16, 14, 16, 14)
            background = rounded(panel)
            setText(searchQuery)
        }

        content.addView(search)
        space(16)

        content.addView(text("STATUS FILTER", 13f, muted, true))

        val filterContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        content.addView(filterContainer)

        content.addView(text("SORT MODS", 13f, muted, true))

        val sortContainer = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
        }

        content.addView(sortContainer)

        content.addView(text("CATEGORIES", 13f, muted, true))

        val categoryContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(categoryContainer)

        val resultsContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
        }

        content.addView(resultsContainer)

        fun renderMods() {
            resultsContainer.removeAllViews()

            val query = searchQuery.trim()

            var filtered = allMods.filter { mod ->
                val matchesSearch =
                    query.isEmpty() ||
                    mod.name.contains(query, ignoreCase = true) ||
                    mod.description.contains(query, ignoreCase = true) ||
                    mod.category.contains(query, ignoreCase = true)

                val matchesCategory =
                    selectedCategory == "All" ||
                    mod.category == selectedCategory

                val matchesStatus = when (selectedFilter) {
                    "Enabled" -> mod.enabled
                    "Disabled" -> !mod.enabled
                    else -> true
                }

                matchesSearch && matchesCategory && matchesStatus
            }

            filtered = when (sortMode) {
                "A-Z" -> filtered.sortedBy { it.name.lowercase() }
                "Z-A" -> filtered.sortedByDescending { it.name.lowercase() }
                else -> filtered
            }

            resultsContainer.addView(
                text(
                    "${filtered.size} results • ${allMods.count { it.enabled }} enabled",
                    14f,
                    muted,
                    true
                )
            )

            if (filtered.isEmpty()) {
                resultsContainer.addView(
                    text("No mods found.", 15f, muted)
                )
                return
            }

            filtered.forEach { mod ->
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = rounded(panel)
                    setPadding(14, 12, 12, 12)
                }

                val labels = LinearLayout(this).apply {
                    orientation = LinearLayout.VERTICAL
                }

                labels.addView(text(mod.name, 16f, white, true))
                labels.addView(text(mod.description, 12f, muted))
                labels.addView(text(mod.category, 11f, accent))

                card.addView(
                    labels,
                    LinearLayout.LayoutParams(0, -2, 1f)
                )

                val toggle = Switch(this).apply {
                    isChecked = mod.enabled

                    setOnCheckedChangeListener { _, checked ->
                        ModRegistry.setEnabled(
                            this@MainActivity,
                            mod.id,
                            checked
                        )
                        renderMods()
                    }
                }

                card.addView(toggle)

                resultsContainer.addView(
                    card,
                    LinearLayout.LayoutParams(-1, -2).apply {
                        bottomMargin = 6
                    }
                )

                resultsContainer.addView(
                    button("⚙ SETTINGS", panel) {
                        showModSettings(mod.id)
                    },
                    LinearLayout.LayoutParams(-1, -2).apply {
                        bottomMargin = 12
                    }
                )
            }
        }

        fun renderCategories() {
            categoryContainer.removeAllViews()

            categories.chunked(2).forEach { pair ->
                val row = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                }

                pair.forEach { category ->
                    val count = if (category == "All") {
                        allMods.size
                    } else {
                        allMods.count { it.category == category }
                    }

                    row.addView(
                        button(
                            "$category ($count)",
                            if (selectedCategory == category) accent else panel
                        ) {
                            selectedCategory = category
                            renderCategories()
                            renderMods()
                        },
                        LinearLayout.LayoutParams(0, -2, 1f).apply {
                            marginEnd = 5
                            bottomMargin = 7
                        }
                    )
                }

                categoryContainer.addView(row)
            }
        }

        fun addChoices(
            container: LinearLayout,
            choices: List<String>,
            selected: String,
            callback: (String) -> Unit
        ) {
            container.removeAllViews()

            choices.forEach { choice ->
                container.addView(
                    button(
                        choice,
                        if (choice == selected) accent else panel
                    ) {
                        callback(choice)
                    },
                    LinearLayout.LayoutParams(0, -2, 1f).apply {
                        marginEnd = 5
                    }
                )
            }
        }

        renderCategories()

        fun renderFilterChoices() {
            addChoices(
                filterContainer,
                listOf("All", "Enabled", "Disabled"),
                selectedFilter
            ) { choice ->
                selectedFilter = choice
                renderFilterChoices()
                renderMods()
            }
        }

        fun renderSortChoices() {
            addChoices(
                sortContainer,
                listOf("Default", "A-Z", "Z-A"),
                sortMode
            ) { choice ->
                sortMode = choice
                renderSortChoices()
                renderMods()
            }
        }

        renderFilterChoices()
        renderSortChoices()

        search.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                searchQuery = s?.toString().orEmpty()
                renderMods()
            }

            override fun afterTextChanged(s: Editable?) {}
        })

        renderMods()
    }


}
