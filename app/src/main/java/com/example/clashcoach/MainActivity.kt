package com.example.clashcoach

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.media.projection.MediaProjectionManager
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import android.widget.*
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts

class MainActivity : ComponentActivity() {
    private lateinit var threat: Spinner
    private lateinit var elixir: SeekBar
    private lateinit var elixirLabel: TextView
    private lateinit var result: TextView
    private lateinit var selected: MutableSet<String>
    private val captureLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { r ->
        if (r.resultCode == Activity.RESULT_OK && r.data != null) {
            val intent = Intent(this, CaptureService::class.java).apply {
                putExtra("resultCode", r.resultCode)
                putExtra("data", r.data)
            }
            startForegroundService(intent)
            if (!Settings.canDrawOverlays(this)) {
                startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION))
                Toast.makeText(this, "Autorise l'affichage par-dessus les autres applications, puis relance l'analyse.", Toast.LENGTH_LONG).show()
            } else {
                startService(Intent(this, CoachOverlayService::class.java))
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selected = mutableSetOf("Chevalier", "Archères", "Géant", "Boule de feu", "Mini P.E.K.K.A", "Squelettes", "Mousquetaire", "Valkyrie")
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 32, 28, 24)
            setBackgroundColor(0xFF101820.toInt())
        }
        fun text(s: String, size: Float, color: Int = 0xFFFFFFFF.toInt()) =
            TextView(this).apply { text = s; textSize = size; setTextColor(color); setPadding(0, 8, 0, 8) }
        root.addView(text("CLASH COACH", 28f))
        root.addView(text("Assistant tactique Android · prototype", 14f, 0xFFB8C7D9.toInt()))
        root.addView(text("Ton deck (coche tes 8 cartes)", 18f))
        CardCatalog.cards.forEach { card ->
            val cb = CheckBox(this).apply {
                this.text = "${card.name} · ${card.cost} élixir"
                setTextColor(0xFFECEFF1.toInt())
                buttonTintList = android.content.res.ColorStateList.valueOf(0xFF69D5C2.toInt())
                isChecked = card.name in selected
                setOnCheckedChangeListener { _, checked ->
                    if (checked && selected.size < 8) selected.add(card.name)
                    else if (!checked) selected.remove(card.name)
                    else { isChecked = false; Toast.makeText(this@MainActivity, "Sélectionne au maximum 8 cartes.", Toast.LENGTH_SHORT).show() }
                }
            }
            root.addView(cb)
        }
        root.addView(text("Menace adverse (sélection manuelle)", 18f))
        threat = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, CardCatalog.threats)
        }
        root.addView(threat)
        root.addView(text("Élixir disponible", 18f))
        elixirLabel = text("5 / 10", 14f, 0xFF80CBC4.toInt())
        root.addView(elixirLabel)
        elixir = SeekBar(this).apply {
            max = 10
            progress = 5
            setOnSeekBarChangeListener(object : android.widget.SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: android.widget.SeekBar?, p: Int, user: Boolean) { elixirLabel.text = "$p / 10" }
                override fun onStartTrackingTouch(s: android.widget.SeekBar?) {}
                override fun onStopTrackingTouch(s: android.widget.SeekBar?) {}
            })
        }
        root.addView(elixir)
        val advise = Button(this).apply {
            text = "ME CONSEILLER UN PLACEMENT"
            setOnClickListener {
                val advice = CoachEngine.recommend(threat.selectedItem.toString(), elixir.progress, selected)
                result.text = "${advice.title}\n\nCARTE : ${advice.card}\n\nPLACEMENT : ${advice.placement}\n\nPOURQUOI : ${advice.reason}\n\nÉLIXIR : ${advice.reserve}\n\nConseil indicatif : vérifie la situation réelle avant de jouer."
            }
        }
        root.addView(advise)
        result = text("Tes recommandations apparaîtront ici.", 15f, 0xFFECEFF1.toInt())
        root.addView(ScrollView(this).apply { addView(result) }, LinearLayout.LayoutParams(-1, 0, 1f))
        val live = Button(this).apply {
            text = "ACTIVER LA CAPTURE D'ÉCRAN"
            setOnClickListener {
                val mgr = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
                captureLauncher.launch(mgr.createScreenCaptureIntent())
            }
        }
        root.addView(live)
        root.addView(text("La capture en direct affiche un panneau OCR. Les cartes, troupes et l'élixir ne sont pas encore reconnus automatiquement : choisis-les manuellement dans cette version.", 12f, 0xFFFFCC80.toInt()))
        setContentView(ScrollView(this).apply { addView(root) })
    }
}
