package app.sweettuner.core

import java.net.URLDecoder
import java.net.URLEncoder
import java.util.Locale

/**
 * A saved combination of tuning, sweetening and reference pitch.
 *
 * The tuning is either a built-in one ([tuningId]) or custom notes ([customMidi], string 6 → 1).
 * The sweetening is either a built-in one ([sweeteningId]) or custom per-string offsets in cents
 * ([customOffsets], string 6 → 1). The app's current settings are stored as a Preset too.
 */
data class Preset(
    val id: String,
    val name: String,
    val tuningId: String? = Tunings.default.id,
    val customMidi: IntArray? = null,
    /** Pitch class (0 = C) of the open chord of a custom tuning, so chord-aware sweetenings work. */
    val chordRoot: Int? = null,
    val sweeteningId: String? = Sweetenings.default.id,
    val customOffsets: DoubleArray? = null,
    val a4: Int = 440,
    val builtIn: Boolean = false,
    val description: String = "",
) {
    val hasCustomTuning: Boolean get() = tuningId == null && customMidi != null
    val hasCustomSweetening: Boolean get() = sweeteningId == null && customOffsets != null

    fun tuning(): Tuning =
        if (hasCustomTuning) Presets.customTuning(customMidi!!, chordRoot) else Tunings.byId(tuningId)

    fun sweetening(): Sweetening =
        if (hasCustomSweetening) Presets.customSweetening(customOffsets!!) else Sweetenings.byId(sweeteningId)

    /** "Open G · Just Chord · 440 Hz" */
    fun summaryLine(): String = "${tuning().name} · ${sweetening().shortName} · $a4 Hz"

    /** Same tuning, sweetening and A4 (names and descriptions are ignored). */
    fun sameSetupAs(o: Preset): Boolean =
        tuningId == o.tuningId &&
            sameInts(customMidi, o.customMidi) &&
            (if (hasCustomTuning) chordRoot == o.chordRoot else true) &&
            sweeteningId == o.sweeteningId &&
            sameDoubles(customOffsets, o.customOffsets) &&
            a4 == o.a4

    /** The same settings with a built-in tuning (custom notes and chord root dropped). */
    fun withTuning(t: Tuning): Preset = copy(
        tuningId = t.id, customMidi = null, chordRoot = null,
        // Custom offsets are per string: keep them only if the string count still matches.
        customOffsets = customOffsets?.takeIf { it.size == t.stringCount },
        sweeteningId = if (customOffsets != null && customOffsets.size != t.stringCount) Sweetenings.default.id else sweeteningId,
    )

    fun withSweetening(s: Sweetening): Preset = copy(sweeteningId = s.id, customOffsets = null)

    private companion object {
        fun sameInts(a: IntArray?, b: IntArray?) = if (a == null || b == null) a == b else a.contentEquals(b)
        fun sameDoubles(a: DoubleArray?, b: DoubleArray?) = if (a == null || b == null) a == b else a.contentEquals(b)
    }
}

object Presets {
    const val CUSTOM_ID = "custom"
    const val OFFSET_LIMIT = 50.0
    /** E1 … E5: generous limits for custom notes. */
    const val MIDI_MIN = 28
    const val MIDI_MAX = 76

    private fun starter(
        id: String, name: String, tuning: String, sweet: String, a4: Int = 440, description: String,
    ) = Preset(
        id = "starter_$id", name = name, tuningId = tuning, sweeteningId = sweet,
        a4 = a4, builtIn = true, description = description,
    )

    /** Ready-made presets to start from. They cannot be edited, but they can be copied. */
    val starters: List<Preset> = listOf(
        starter(
            "electric_bf", "Electric · Buzz Feiten", "standard", Sweetening.BUZZ_FEITEN,
            description = "A gentle all-round sweetening for electric guitar in standard tuning.",
        ),
        starter(
            "distortion", "Electric · High gain", "standard", Sweetening.JUST_THIRDS,
            description = "B string 13.7 ¢ low, so major chords stop beating under heavy distortion.",
        ),
        starter(
            "acoustic", "Acoustic · Capo-friendly", "standard", Sweetening.ACOUSTIC,
            description = "Graded flat offsets that compensate for fretting and capo sharpness.",
        ),
        starter(
            "studio", "Studio · Equal temperament", "standard", Sweetening.EQUAL,
            description = "Plain equal temperament, to match keyboards and backing tracks exactly.",
        ),
        starter(
            "drop_d", "Drop D · Buzz Feiten", "drop_d", Sweetening.BUZZ_FEITEN,
            description = "Drop D for riffs and low D roots, with −4 ¢ on the dropped string.",
        ),
        starter(
            "eb", "Half step down · Buzz Feiten", "eb_standard", Sweetening.BUZZ_FEITEN,
            description = "E♭ standard for looser strings and lower keys, with Buzz Feiten offsets.",
        ),
        starter(
            "slide_g", "Slide · Open G (pure)", "open_g", Sweetening.JUST_CHORD,
            description = "Every string on a pure interval: a beatless open chord for slide.",
        ),
        starter(
            "slide_d", "Slide · Open D (pure)", "open_d", Sweetening.JUST_CHORD,
            description = "Open D with a pure open chord, for slide and fingerstyle.",
        ),
        starter(
            "dadgad", "Celtic · DADGAD", "dadgad", Sweetening.JUST_CHORD_HALF,
            description = "Half the just-intonation correction: sweet drones, safe fretted melodies.",
        ),
        starter(
            "orchestra", "Orchestra · A4 = 442 Hz", "standard", Sweetening.EQUAL, a4 = 442,
            description = "For ensembles tuned to A = 442 Hz, common in European orchestras.",
        ),
    )

    fun customTuning(midi: IntArray, chordRoot: Int?): Tuning {
        val notes = midi.joinToString(" ") { Music.noteName(it, false) }
        return Tuning(
            id = CUSTOM_ID,
            name = "Custom ($notes)",
            family = TuningFamily.CUSTOM,
            midi = midi.copyOf(),
            chordRoot = chordRoot,
            chordName = chordRoot?.let { "${Music.noteName(it, false)}-rooted open" },
            summary = "Your own notes: $notes.",
            details = "A tuning defined in one of your presets. " +
                (if (chordRoot != null) "Its open strings are treated as a chord rooted on " +
                    "${Music.noteName(chordRoot, false)}, so Just Thirds and Just Open Chord can use it."
                else "No chord root is set, so Just Open Chord has no effect on it."),
        )
    }

    fun customSweetening(offsets: DoubleArray): Sweetening = Sweetening(
        id = CUSTOM_ID,
        name = "Custom offsets",
        shortName = "Custom",
        kind = SweetKind.PER_STRING,
        perString = offsets.copyOf(),
        summary = "Your own per-string offsets: " + offsets.joinToString(" ") { Music.formatCents(it) } + " ¢.",
        details = "Offsets defined in one of your presets. A good way to build them: tune the guitar " +
            "by ear until your reference chords sound right, read each string's deviation in cents " +
            "with Equal Temperament, and enter those values.",
        howTo = "Tune each open string to the shown target.",
        source = "Defined by you.",
    )

    /** A new id for a user preset. */
    fun newId(): String = "u" + java.lang.Long.toString(System.currentTimeMillis(), 36)

    // ------------------------------------------------------------------ storage

    private const val VERSION = "v1"
    private const val NONE = "-"

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")
    private fun dec(s: String) = URLDecoder.decode(s, "UTF-8")

    /** One line of text; [decode] reads it back. */
    fun encode(p: Preset): String = listOf(
        VERSION,
        enc(p.id),
        enc(p.name),
        p.tuningId ?: NONE,
        p.customMidi?.joinToString(",") ?: NONE,
        p.chordRoot?.toString() ?: NONE,
        p.sweeteningId ?: NONE,
        p.customOffsets?.joinToString(",") { String.format(Locale.ROOT, "%.1f", it) } ?: NONE,
        p.a4.toString(),
        enc(p.description),
    ).joinToString("|")

    /** Null if the line is damaged or refers to something that no longer exists. */
    fun decode(line: String): Preset? = try {
        val f = line.trim().split("|")
        require(f.size >= 9 && f[0] == VERSION)
        val tuningId = f[3].takeIf { it != NONE }
        val midi = f[4].takeIf { it != NONE }?.split(",")?.map { it.toInt().coerceIn(MIDI_MIN, MIDI_MAX) }?.toIntArray()
        val root = f[5].takeIf { it != NONE }?.toInt()?.let { Math.floorMod(it, 12) }
        val sweetId = f[6].takeIf { it != NONE }
        val offsets = f[7].takeIf { it != NONE }?.split(",")
            ?.map { it.toDouble().coerceIn(-OFFSET_LIMIT, OFFSET_LIMIT) }?.toDoubleArray()
        require(tuningId != null || (midi != null && midi.isNotEmpty()))
        require(sweetId != null || offsets != null)
        if (tuningId != null) require(Tunings.all.any { it.id == tuningId })
        if (sweetId != null) require(Sweetenings.all.any { it.id == sweetId })
        val strings = midi?.size ?: Tunings.byId(tuningId).stringCount
        if (offsets != null) require(offsets.size == strings)
        Preset(
            id = dec(f[1]),
            name = dec(f[2]),
            tuningId = tuningId,
            customMidi = if (tuningId == null) midi else null,
            chordRoot = if (tuningId == null) root else null,
            sweeteningId = sweetId,
            customOffsets = if (sweetId == null) offsets else null,
            a4 = f[8].toInt().coerceIn(A4_MIN, A4_MAX),
            description = f.getOrNull(9)?.let { dec(it) } ?: "",
        )
    } catch (e: Exception) {
        null
    }

    fun encodeList(list: List<Preset>): String = list.joinToString("\n") { encode(it) }

    fun decodeList(text: String?): List<Preset> =
        text.orEmpty().lines().filter { it.isNotBlank() }.mapNotNull { decode(it) }

    const val A4_MIN = 415
    const val A4_MAX = 466
}
