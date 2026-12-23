package app.sweettuner

import android.app.Activity
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.util.TypedValue
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import app.sweettuner.core.Music
import app.sweettuner.core.Preset
import app.sweettuner.core.Presets
import app.sweettuner.core.Sweetenings
import app.sweettuner.core.Tuning
import app.sweettuner.core.Tunings
import app.sweettuner.ui.padForSystemBars
import java.util.Locale

/**
 * Creates or edits a custom preset: name, tuning (built-in or custom notes, with an optional
 * open-chord root), sweetening (built-in or custom per-string offsets) and A4.
 */
class PresetEditorActivity : Activity() {

    private lateinit var prefs: Prefs
    private var editingId: String? = null

    // Editor state
    private var name = ""
    private var tuningIndex = 0                 // index in Tunings.all, or CUSTOM = Tunings.all.size
    private var midi = Tunings.STANDARD_MIDI.copyOf()
    private var chordRoot: Int? = null
    private var sweetIndex = 0                  // index in Sweetenings.all, or Sweetenings.all.size = custom
    private var offsets = DoubleArray(6)
    private var a4 = 440

    private lateinit var tuningDetail: LinearLayout
    private lateinit var sweetDetail: LinearLayout
    private lateinit var a4Value: TextView

    private val customTuning get() = tuningIndex == Tunings.all.size
    private val customSweet get() = sweetIndex == Sweetenings.all.size

    private val bg = 0xFF0D0F12.toInt()
    private val card = 0xFF161A20.toInt()
    private val fg = 0xFFF2F2F2.toInt()
    private val dim = 0xFF9AA1AC.toInt()
    private val faint = 0xFF2A2F37.toInt()
    private val accent = 0xFFE8B04B.toInt()
    private val danger = 0xFFF87171.toInt()
    private val mono = Typeface.create(Typeface.MONOSPACE, Typeface.NORMAL)
    private val medium = Typeface.create("sans-serif-medium", Typeface.NORMAL)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = Prefs(this)

        val edit = intent.getStringExtra(EXTRA_EDIT)?.let { id -> prefs.customPresets.firstOrNull { it.id == id } }
        val copy = intent.getStringExtra(EXTRA_COPY)?.let { prefs.presetById(it) }
        val start = edit ?: copy ?: prefs.current
        editingId = edit?.id
        name = when {
            edit != null -> edit.name
            copy != null -> "${copy.name} (copy)"
            else -> "My preset"
        }
        load(start)

        val scroll = ScrollView(this).apply { setBackgroundColor(bg); isFillViewport = true }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(16), dp(8), dp(16), dp(32))
        }
        scroll.addView(content, MATCH_PARENT, WRAP_CONTENT)
        scroll.padForSystemBars(ime = true)
        setContentView(scroll)
        build(content)
    }

    private fun load(p: Preset) {
        val t = p.tuning()
        tuningIndex = if (p.hasCustomTuning) Tunings.all.size else Tunings.all.indexOfFirst { it.id == t.id }.coerceAtLeast(0)
        midi = t.midi.copyOf()
        chordRoot = if (p.hasCustomTuning) p.chordRoot else t.chordRoot
        sweetIndex = if (p.hasCustomSweetening) Sweetenings.all.size
        else Sweetenings.all.indexOfFirst { it.id == p.sweeteningId }.coerceAtLeast(0)
        offsets = p.sweetening().offsets(t).copyOf()
        a4 = p.a4
    }

    /** The tuning as currently edited. */
    private fun tuning(): Tuning =
        if (customTuning) Presets.customTuning(midi, chordRoot) else Tunings.all[tuningIndex]

    // ------------------------------------------------------------------ layout

    private fun build(content: LinearLayout) {
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, dp(4), 0, dp(12))
            addView(label("‹", 34f, fg).apply {
                setPadding(dp(4), 0, dp(16), dp(4))
                setOnClickListener { finish() }
                contentDescription = "Back"
            })
            addView(label(if (editingId != null) "Edit preset" else "New preset", 21f, fg, medium))
        })

        section(content, "NAME")
        content.addView(EditText(this).apply {
            setText(name)
            setSingleLine(true)
            setTextColor(fg)
            setHintTextColor(dim)
            hint = "Preset name"
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
            addTextChangedListener(watcher { name = it })
        })

        section(content, "TUNING")
        content.addView(spinner(Tunings.all.map { it.name } + "Custom notes…", tuningIndex) { i ->
            if (i == tuningIndex) return@spinner
            if (i == Tunings.all.size) {
                // Start the custom notes from the tuning that was selected.
                midi = Tunings.all[tuningIndex.coerceIn(0, Tunings.all.size - 1)].midi.copyOf()
            } else {
                midi = Tunings.all[i].midi.copyOf()
                chordRoot = Tunings.all[i].chordRoot
            }
            tuningIndex = i
            renderTuning(); renderSweet()
        })
        tuningDetail = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(tuningDetail)

        section(content, "SWEETENING")
        content.addView(spinner(Sweetenings.all.map { it.name } + "Custom offsets…", sweetIndex) { i ->
            if (i == sweetIndex) return@spinner
            if (i == Sweetenings.all.size) {
                // Start the custom offsets from the sweetening that was selected, ready to tweak.
                offsets = Sweetenings.all[sweetIndex.coerceIn(0, Sweetenings.all.size - 1)].offsets(tuning()).copyOf()
            }
            sweetIndex = i
            renderSweet()
        })
        sweetDetail = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(sweetDetail)

        section(content, "REFERENCE PITCH")
        content.addView(LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            addView(stepButton("−") { setA4(a4 - 1) })
            a4Value = label("", 18f, fg, mono).apply {
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f)
            }
            addView(a4Value)
            addView(stepButton("+") { setA4(a4 + 1) })
            addView(label("440", 14f, dim, medium).apply {
                setPadding(dp(14), dp(10), dp(4), dp(10))
                setOnClickListener { setA4(440) }
            })
        })
        setA4(a4)

        content.addView(View(this), MATCH_PARENT, dp(24))
        content.addView(button("Save and use", accent, filled = true) { save() })
        if (editingId != null) content.addView(button("Delete preset", danger, filled = false) {
            prefs.deletePreset(editingId!!)
            finish()
        })
        content.addView(button("Cancel", dim, filled = false) { finish() })

        renderTuning()
        renderSweet()
    }

    private fun renderTuning() {
        tuningDetail.removeAllViews()
        val t = tuning()
        if (!customTuning) {
            tuningDetail.addView(info(t.fullNotes()))
            return
        }
        tuningDetail.addView(paragraph("Set each open string, from the lowest (6) to the highest (1).", dim))
        for (i in midi.indices) {
            val value = label(Music.fullName(midi[i], false), 17f, fg, mono).apply {
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(dp(72), WRAP_CONTENT)
            }
            tuningDetail.addView(row(
                "String ${midi.size - i}",
                stepButton("−") { midi[i] = (midi[i] - 1).coerceAtLeast(Presets.MIDI_MIN); renderTuning(); renderSweet() },
                value,
                stepButton("+") { midi[i] = (midi[i] + 1).coerceAtMost(Presets.MIDI_MAX); renderTuning(); renderSweet() },
            ))
        }
        val rootName = chordRoot?.let { Music.noteName(it, false) } ?: "None"
        tuningDetail.addView(row(
            "Open chord root",
            stepButton("−") { chordRoot = cycleRoot(chordRoot, -1); renderTuning(); renderSweet() },
            label(rootName, 17f, fg, mono).apply {
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(dp(72), WRAP_CONTENT)
            },
            stepButton("+") { chordRoot = cycleRoot(chordRoot, +1); renderTuning(); renderSweet() },
        ))
        tuningDetail.addView(paragraph(
            "Set the root if the open strings form a chord (for example D for D A D F♯ A D): " +
                "Just Thirds and Just Open Chord then tune against it.", dim,
        ))
    }

    /** None → C → C♯ … B → None, in either direction. */
    private fun cycleRoot(r: Int?, step: Int): Int? {
        val pos = (r ?: -1) + 1 + step          // 0 = None, 1..12 = C..B
        val wrapped = Math.floorMod(pos, 13)
        return if (wrapped == 0) null else wrapped - 1
    }

    private fun renderSweet() {
        sweetDetail.removeAllViews()
        val t = tuning()
        if (!customSweet) {
            val s = Sweetenings.all[sweetIndex]
            val reason = s.notApplicableReason(t)
            sweetDetail.addView(info(
                if (reason != null) "No effect on this tuning"
                else "6→1:  " + s.offsets(t).joinToString("  ") { if (it == 0.0) "0" else Music.formatCents(it) } + " ¢",
            ))
            return
        }
        if (offsets.size != t.stringCount) offsets = DoubleArray(t.stringCount)
        sweetDetail.addView(paragraph(
            "Cents from equal temperament for each open string: negative is flat, positive is sharp " +
                "(±${Presets.OFFSET_LIMIT.toInt()} ¢). The buttons step by 0.5 ¢; type a value for finer steps.", dim,
        ))
        for (i in offsets.indices) {
            val field = EditText(this).apply {
                setText(fmt(offsets[i]))
                setSingleLine(true)
                gravity = Gravity.CENTER
                setTextColor(fg)
                typeface = mono
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 17f)
                inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL or InputType.TYPE_NUMBER_FLAG_SIGNED
                layoutParams = LinearLayout.LayoutParams(dp(88), WRAP_CONTENT)
                addTextChangedListener(watcher { txt ->
                    txt.replace(',', '.').replace('−', '-').toDoubleOrNull()?.let {
                        offsets[i] = it.coerceIn(-Presets.OFFSET_LIMIT, Presets.OFFSET_LIMIT)
                    }
                })
            }
            fun step(d: Double) {
                offsets[i] = (Math.round((offsets[i] + d) * 10.0) / 10.0).coerceIn(-Presets.OFFSET_LIMIT, Presets.OFFSET_LIMIT)
                field.setText(fmt(offsets[i]))
            }
            sweetDetail.addView(row(
                "String ${t.stringNumber(i)} · ${t.fullName(i)}",
                stepButton("−") { step(-0.5) }, field, stepButton("+") { step(+0.5) },
            ))
        }
    }

    private fun setA4(v: Int) {
        a4 = v.coerceIn(Presets.A4_MIN, Presets.A4_MAX)
        a4Value.text = "A4 = $a4 Hz"
    }

    private fun save() {
        val t = tuning()
        val preset = Preset(
            id = editingId ?: Presets.newId(),
            name = name.trim().ifEmpty { "My preset" },
            tuningId = if (customTuning) null else t.id,
            customMidi = if (customTuning) midi.copyOf() else null,
            chordRoot = if (customTuning) chordRoot else null,
            sweeteningId = if (customSweet) null else Sweetenings.all[sweetIndex].id,
            customOffsets = if (customSweet) offsets.map { Math.round(it * 10.0) / 10.0 }.toDoubleArray() else null,
            a4 = a4,
        )
        prefs.savePreset(preset)
        prefs.applyPreset(preset)
        finish()
    }

    // ------------------------------------------------------------------ helpers

    private fun fmt(v: Double) = String.format(Locale.US, "%.1f", v)

    private fun dp(v: Int): Int = (v * resources.displayMetrics.density).toInt()

    private fun label(s: String, sizeSp: Float, color: Int, face: Typeface? = null) = TextView(this).apply {
        text = s
        setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp)
        setTextColor(color)
        if (face != null) typeface = face
    }

    private fun paragraph(s: String, color: Int) = label(s, 13.5f, color).apply {
        setLineSpacing(0f, 1.2f)
        setPadding(0, dp(6), 0, dp(6))
    }

    private fun info(s: String) = label(s, 13.5f, accent, mono).apply { setPadding(dp(4), dp(8), 0, dp(4)) }

    private fun section(parent: LinearLayout, s: String) {
        parent.addView(label(s, 13f, accent, medium).apply {
            letterSpacing = 0.16f
            setPadding(0, dp(20), 0, dp(6))
        })
    }

    private fun stepButton(s: String, onClick: () -> Unit) = label(s, 22f, accent, medium).apply {
        gravity = Gravity.CENTER
        minWidth = dp(48); minHeight = dp(44)
        background = GradientDrawable().apply { setCornerRadius(dp(10).toFloat()); setStroke(dp(1), faint) }
        setOnClickListener { onClick() }
    }

    private fun row(title: String, minus: View, value: View, plus: View) = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER_VERTICAL
        setPadding(dp(12), dp(6), dp(8), dp(6))
        background = GradientDrawable().apply { setCornerRadius(dp(12).toFloat()); setColor(card) }
        layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { bottomMargin = dp(6) }
        addView(label(title, 14f, fg).apply { layoutParams = LinearLayout.LayoutParams(0, WRAP_CONTENT, 1f) })
        addView(minus); addView(value); addView(plus)
    }

    private fun button(s: String, color: Int, filled: Boolean, onClick: () -> Unit) =
        label(s, 15f, if (filled) bg else color, medium).apply {
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(14), dp(16), dp(14))
            background = GradientDrawable().apply {
                setCornerRadius(dp(14).toFloat())
                if (filled) setColor(color) else setStroke(dp(1), color)
            }
            layoutParams = LinearLayout.LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { bottomMargin = dp(10) }
            setOnClickListener { onClick() }
        }

    private fun spinner(items: List<String>, selected: Int, onSelect: (Int) -> Unit) = Spinner(this).apply {
        adapter = ArrayAdapter(this@PresetEditorActivity, android.R.layout.simple_spinner_item, items).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }
        setSelection(selected)
        onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) = onSelect(position)
            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun watcher(onText: (String) -> Unit) = object : TextWatcher {
        override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
        override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
        override fun afterTextChanged(s: Editable?) = onText(s?.toString().orEmpty())
    }

    companion object {
        const val EXTRA_EDIT = "edit_id"
        const val EXTRA_COPY = "copy_id"
    }
}
