
package com.lunarmobile.app

import android.content.Context

data class HudElement(
    val id: String,
    val name: String,
    val description: String,
    val defaultX: Float,
    val defaultY: Float,
    val defaultScale: Float = 1f,
    val defaultVisible: Boolean = true
)

data class HudElementState(
    val element: HudElement,
    val x: Float,
    val y: Float,
    val scale: Float,
    val visible: Boolean
)

object HudSettings {

    private const val PREFS = "lunar_hud_preferences"

    private val elements = listOf(
        HudElement(
            "fps", "FPS Counter",
            "Display frames per second",
            0.05f, 0.05f
        ),
        HudElement(
            "cps", "CPS Counter",
            "Display clicks per second",
            0.05f, 0.15f
        ),
        HudElement(
            "keystrokes", "Keystrokes",
            "Display movement keys",
            0.80f, 0.70f
        ),
        HudElement(
            "coordinates", "Coordinates",
            "Display player coordinates",
            0.05f, 0.25f
        ),
        HudElement(
            "ping", "Ping",
            "Display network latency",
            0.05f, 0.35f
        ),
        HudElement(
            "armor_status", "Armor Status",
            "Display equipped armor",
            0.80f, 0.20f
        ),
        HudElement(
            "item_counter", "Item Counter",
            "Display item counts",
            0.80f, 0.40f
        ),
        HudElement(
            "memory", "Memory",
            "Display memory usage",
            0.05f, 0.45f
        ),
        HudElement(
            "combo_counter", "Combo Counter",
            "Display consecutive hits",
            0.45f, 0.10f
        ),
        HudElement(
            "potion_effects", "Potion Effects",
            "Display active potion effects",
            0.80f, 0.05f
        )
    )

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun getElements(): List<HudElement> = elements

    fun getElement(context: Context, id: String): HudElementState? {
        val element = elements.find { it.id == id } ?: return null
        val p = prefs(context)

        return HudElementState(
            element = element,
            x = p.getFloat("${id}_x", element.defaultX),
            y = p.getFloat("${id}_y", element.defaultY),
            scale = p.getFloat("${id}_scale", element.defaultScale),
            visible = p.getBoolean("${id}_visible", element.defaultVisible)
        )
    }

    fun getAll(context: Context): List<HudElementState> =
        elements.mapNotNull { getElement(context, it.id) }

    fun savePosition(
        context: Context,
        id: String,
        x: Float,
        y: Float
    ) {
        if (elements.none { it.id == id }) return

        prefs(context).edit()
            .putFloat("${id}_x", x.coerceIn(0f, 1f))
            .putFloat("${id}_y", y.coerceIn(0f, 1f))
            .apply()
    }

    fun saveScale(
        context: Context,
        id: String,
        scale: Float
    ) {
        if (elements.none { it.id == id }) return

        prefs(context).edit()
            .putFloat("${id}_scale", scale.coerceIn(0.5f, 2f))
            .apply()
    }

    fun setVisible(
        context: Context,
        id: String,
        visible: Boolean
    ) {
        if (elements.none { it.id == id }) return

        prefs(context).edit()
            .putBoolean("${id}_visible", visible)
            .apply()
    }

    fun resetElement(context: Context, id: String) {
        val element = elements.find { it.id == id } ?: return

        prefs(context).edit()
            .remove("${id}_x")
            .remove("${id}_y")
            .remove("${id}_scale")
            .remove("${id}_visible")
            .apply()
    }

    fun resetAll(context: Context) {
        prefs(context).edit().clear().apply()
    }
}
