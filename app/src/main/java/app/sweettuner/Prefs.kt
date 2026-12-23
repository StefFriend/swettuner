package app.sweettuner

import android.content.Context
import app.sweettuner.core.Preset
import app.sweettuner.core.Presets
import app.sweettuner.core.Sweetening
import app.sweettuner.core.Sweetenings
import app.sweettuner.core.Tuning
import app.sweettuner.core.Tunings

/** Saved settings: the current setup, the user's presets and display options. */
class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("sweet_tuner", Context.MODE_PRIVATE)

    /** The tuning, sweetening and A4 in use, stored in the same format as a preset. */
    var current: Preset
        get() = sp.getString(KEY_CURRENT, null)?.let { Presets.decode(it) } ?: legacyCurrent()
        set(v) = sp.edit().putString(KEY_CURRENT, Presets.encode(v.copy(id = "current", name = "Current"))).apply()

    // Version 1.0 stored three separate keys: read them once so an update keeps the user's choice.
    private fun legacyCurrent() = Preset(
        id = "current", name = "Current",
        tuningId = Tunings.byId(sp.getString(KEY_LEGACY_TUNING, null)).id,
        sweeteningId = Sweetenings.byId(sp.getString(KEY_LEGACY_SWEET, null)).id,
        a4 = sp.getInt(KEY_LEGACY_A4, 440).coerceIn(A4_MIN, A4_MAX),
    )

    fun setTuning(t: Tuning) { current = current.withTuning(t) }
    fun setSweetening(s: Sweetening) { current = current.withSweetening(s) }

    /** Reference pitch for A4 in Hz. */
    var a4: Int
        get() = current.a4
        set(v) { current = current.copy(a4 = v.coerceIn(A4_MIN, A4_MAX)) }

    // ------------------------------------------------------------------ presets

    var customPresets: List<Preset>
        get() = Presets.decodeList(sp.getString(KEY_PRESETS, null))
        set(v) = sp.edit().putString(KEY_PRESETS, Presets.encodeList(v)).apply()

    val allPresets: List<Preset> get() = Presets.starters + customPresets

    fun presetById(id: String?): Preset? = allPresets.firstOrNull { it.id == id }

    private var activePresetId: String?
        get() = sp.getString(KEY_ACTIVE, null)
        set(v) = sp.edit().putString(KEY_ACTIVE, v).apply()

    /** The preset last applied, as long as the settings still match it. */
    fun activePreset(): Preset? {
        val cur = current
        return presetById(activePresetId)?.takeIf { it.sameSetupAs(cur) }
            ?: allPresets.firstOrNull { it.sameSetupAs(cur) }
    }

    fun applyPreset(p: Preset) {
        current = p
        activePresetId = p.id
    }

    /** Adds the preset, or replaces the one with the same id. */
    fun savePreset(p: Preset) {
        val list = customPresets.toMutableList()
        val i = list.indexOfFirst { it.id == p.id }
        if (i >= 0) list[i] = p else list += p
        customPresets = list
    }

    fun deletePreset(id: String) {
        customPresets = customPresets.filterNot { it.id == id }
        if (activePresetId == id) activePresetId = null
    }

    // ------------------------------------------------------------------ display

    /** Strobe display instead of the needle. */
    var strobe: Boolean
        get() = sp.getBoolean(KEY_STROBE, false)
        set(v) = sp.edit().putBoolean(KEY_STROBE, v).apply()

    companion object {
        const val A4_MIN = Presets.A4_MIN
        const val A4_MAX = Presets.A4_MAX
        private const val KEY_CURRENT = "current_v2"
        private const val KEY_PRESETS = "custom_presets_v1"
        private const val KEY_ACTIVE = "active_preset"
        private const val KEY_STROBE = "display_strobe"
        private const val KEY_LEGACY_TUNING = "tuning"
        private const val KEY_LEGACY_SWEET = "sweetening"
        private const val KEY_LEGACY_A4 = "a4"
    }
}
