
package com.lunarmobile.app

import android.content.Context

enum class SettingType {
    SWITCH,
    CHOICE,
    SLIDER
}

data class ModSetting(
    val id: String,
    val title: String,
    val type: SettingType,
    val defaultValue: String,
    val options: List<String> = emptyList(),
    val min: Int = 0,
    val max: Int = 100
)

data class LunarMod(
    val id: String,
    val name: String,
    val category: String,
    val description: String,
    val settings: List<ModSetting>,
    var enabled: Boolean = false
)

object ModRegistry {

    private fun toggle(id: String, title: String, default: Boolean = true) =
        ModSetting(id, title, SettingType.SWITCH, default.toString())

    private fun choice(
        id: String,
        title: String,
        options: List<String>,
        default: String = options.first()
    ) = ModSetting(id, title, SettingType.CHOICE, default, options)

    private fun slider(
        id: String,
        title: String,
        min: Int,
        max: Int,
        default: Int
    ) = ModSetting(id, title, SettingType.SLIDER, default.toString(), min = min, max = max)

    val mods = mutableListOf(

        LunarMod("item_physics", "Item Physics", "Visual",
            "Realistic dropped item movement and rotation",
            listOf(
                choice("physics_mode", "Physics Mode", listOf("Realistic", "Simple", "Disabled"), "Realistic"),
                slider("rotation_speed", "Rotation Speed", 0, 100, 50),
                toggle("item_bounce", "Item Bounce"),
                toggle("item_shadow", "Item Shadow"),
                slider("animation_speed", "Animation Speed", 1, 100, 50)
            )
        ),

        LunarMod("freelook", "Freelook", "Movement & Camera",
            "Look around without changing player direction",
            listOf(
                choice("control_mode", "Control Mode", listOf("Hold", "Toggle"), "Hold"),
                slider("camera_sensitivity", "Camera Sensitivity", 1, 100, 50),
                slider("horizontal_speed", "Horizontal Speed", 1, 100, 50),
                slider("vertical_speed", "Vertical Speed", 1, 100, 50),
                toggle("invert_y", "Invert Y Axis", false)
            )
        ),

        LunarMod("zoom", "Zoom", "Visual", "Zoom in on the Minecraft world",
            listOf(
                slider("zoom_level", "Zoom Level", 2, 50, 10),
                toggle("smooth_camera", "Smooth Camera"),
                slider("zoom_sensitivity", "Zoom Sensitivity", 1, 100, 50),
                choice("zoom_mode", "Zoom Mode", listOf("Hold", "Toggle"), "Hold")
            )
        ),

        LunarMod("toggle_sprint", "Toggle Sprint", "Movement",
            "Toggle automatic sprinting",
            listOf(
                choice("sprint_mode", "Sprint Mode", listOf("Toggle", "Hold"), "Toggle"),
                toggle("sprint_on_forward", "Sprint When Moving Forward"),
                toggle("keep_sprinting", "Keep Sprinting")
            )
        ),

        LunarMod("toggle_sneak", "Toggle Sneak", "Movement",
            "Toggle sneaking",
            listOf(
                choice("sneak_mode", "Sneak Mode", listOf("Toggle", "Hold"), "Toggle"),
                toggle("stop_sneak_inventory", "Stop Sneaking in Inventory")
            )
        ),

        LunarMod("keystrokes", "Keystrokes", "HUD",
            "Display movement keys",
            listOf(
                toggle("show_wasd", "Show WASD"),
                toggle("show_mouse", "Show Mouse Buttons"),
                toggle("show_space", "Show Spacebar"),
                toggle("show_cps", "Show CPS"),
                slider("scale", "Size", 50, 150, 100),
                choice("style", "Style", listOf("Default", "Compact", "Modern"))
            )
        ),

        LunarMod("fps", "FPS Counter", "HUD", "Display frames per second",
            listOf(
                toggle("show_label", "Show FPS Label"),
                choice("position", "Position", listOf("Top Left", "Top Right", "Bottom Left", "Bottom Right")),
                slider("text_size", "Text Size", 8, 30, 14),
                choice("color", "Text Color", listOf("White", "Green", "Blue", "Yellow"))
            )
        ),

        LunarMod("cps", "CPS Counter", "HUD", "Display clicks per second",
            listOf(
                toggle("left_click", "Show Left Clicks"),
                toggle("right_click", "Show Right Clicks"),
                slider("duration", "CPS Duration", 1, 10, 5),
                choice("position", "Position", listOf("Top Left", "Top Right", "Bottom Left", "Bottom Right"))
            )
        ),

        LunarMod("coordinates", "Coordinates", "HUD", "Display player coordinates",
            listOf(
                toggle("show_x", "Show X"),
                toggle("show_y", "Show Y"),
                toggle("show_z", "Show Z"),
                toggle("show_direction", "Show Direction"),
                choice("format", "Number Format", listOf("Integer", "Decimal"))
            )
        ),

        LunarMod("armor_status", "Armor Status", "HUD", "Display equipped armor",
            listOf(
                toggle("show_durability", "Show Durability"),
                toggle("show_icons", "Show Armor Icons"),
                choice("position", "Position", listOf("Left", "Right", "Top", "Bottom")),
                slider("scale", "Icon Size", 50, 150, 100)
            )
        ),

        LunarMod("item_counter", "Item Counter", "HUD", "Display item counts",
            listOf(
                toggle("show_stack", "Show Stack Count"),
                toggle("show_durability", "Show Durability"),
                choice("position", "Position", listOf("Left", "Right", "Top", "Bottom"))
            )
        ),

        LunarMod("ping", "Ping", "HUD", "Display network latency",
            listOf(
                toggle("show_ms", "Show MS"),
                slider("refresh_rate", "Refresh Rate", 1, 10, 2),
                choice("position", "Position", listOf("Top Left", "Top Right", "Bottom Left", "Bottom Right"))
            )
        ),

        LunarMod("memory", "Memory", "HUD", "Display memory usage",
            listOf(
                toggle("show_percent", "Show Percentage"),
                toggle("show_mb", "Show MB"),
                slider("refresh_rate", "Refresh Rate", 1, 10, 2),
                choice("position", "Position", listOf("Top Left", "Top Right", "Bottom Left", "Bottom Right"))
            )
        ),

        LunarMod("combo_counter", "Combo Counter", "PvP", "Display consecutive hits",
            listOf(
                toggle("show_best", "Show Best Combo"),
                toggle("show_current", "Show Current Combo"),
                slider("reset_delay", "Reset Delay", 1, 10, 3),
                choice("position", "Position", listOf("Center", "Top", "Bottom"))
            )
        ),

        LunarMod("crosshair", "Crosshair", "PvP", "Customize the crosshair",
            listOf(
                choice("style", "Crosshair Style", listOf("Default", "Cross", "Dot", "Circle")),
                slider("size", "Size", 1, 20, 5),
                slider("thickness", "Thickness", 1, 10, 2),
                slider("gap", "Gap", 0, 10, 3),
                choice("color", "Color", listOf("White", "Red", "Green", "Blue", "Yellow"))
            )
        ),

        LunarMod("potion_effects", "Potion Effects", "HUD", "Display active potion effects",
            listOf(
                toggle("show_icons", "Show Icons"),
                toggle("show_duration", "Show Duration"),
                toggle("show_amplifier", "Show Amplifier"),
                choice("position", "Position", listOf("Left", "Right"))
            )
        ),

        LunarMod("waypoints", "Waypoints", "World", "Mark locations in the world",
            listOf(
                toggle("show_distance", "Show Distance"),
                toggle("show_beam", "Show Beam"),
                toggle("show_name", "Show Name"),
                slider("render_distance", "Render Distance", 16, 512, 128)
            )
        )
    )

    fun load(context: Context) {
        val prefs = context.getSharedPreferences("lunar_mod_preferences", Context.MODE_PRIVATE)
        mods.forEach { it.enabled = prefs.getBoolean(it.id, false) }
    }

    fun setEnabled(context: Context, id: String, enabled: Boolean) {
        val mod = getMod(id) ?: return
        mod.enabled = enabled
        context.getSharedPreferences("lunar_mod_preferences", Context.MODE_PRIVATE)
            .edit().putBoolean(id, enabled).apply()
    }

    fun getMod(id: String): LunarMod? = mods.find { it.id == id }

    fun getModsByCategory(category: String): List<LunarMod> =
        mods.filter { it.category == category }

    fun getCategories(): List<String> =
        mods.map { it.category }.distinct()
}
