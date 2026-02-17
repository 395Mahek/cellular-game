package com.example.cellularmasrer

import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var tvScore: TextView
    private lateinit var tvLives: TextView
    private lateinit var tvValueI: TextView
    private lateinit var tvValueJ: TextView
    private lateinit var tvResult: TextView
    private lateinit var optionButtons: List<Button>

    private var intScore = 0
    private var intLives = 3
    private var correctN = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvScore = findViewById(R.id.tvScore)
        tvLives = findViewById(R.id.tvLives)
        tvValueI = findViewById(R.id.tvValueI)
        tvValueJ = findViewById(R.id.tvValueJ)
        tvResult = findViewById(R.id.tvResult)

        optionButtons = listOf(
            findViewById(R.id.btnOption1),
            findViewById(R.id.btnOption2),
            findViewById(R.id.btnOption3)
        )

        generateLevel()

        optionButtons.forEach { btn ->
            btn.setOnClickListener { validateChoice(btn) }
        }
    }

    private fun generateLevel() {
        if (intLives <= 0) {
            tvResult.text = "TERMINATED\nFINAL SCORE: $intScore"
            tvResult.setTextColor(Color.parseColor("#FF00FF"))
            optionButtons.forEach { it.visibility = View.GONE }
            return
        }

        tvResult.text = ""

        // Randomly generate i and j (Mobile Computing parameters)
        val i = Random.nextInt(1, 4)
        val j = Random.nextInt(1, 4)

        tvValueI.text = "i: $i"
        tvValueJ.text = "j: $j"

        // Concept: Cluster Size N = i^2 + ij + j^2
        correctN = (i * i) + (i * j) + (j * j)

        val answers = mutableSetOf(correctN)
        while (answers.size < 3) {
            val decoy = correctN + Random.nextInt(-4, 5)
            if (decoy > 0 && decoy != correctN) answers.add(decoy)
        }

        val shuffled = answers.toList().shuffled()
        for (k in optionButtons.indices) {
            optionButtons[k].text = shuffled[k].toString()
            optionButtons[k].isEnabled = true
            optionButtons[k].setBackgroundColor(Color.parseColor("#222222"))
            optionButtons[k].setTextColor(Color.parseColor("#00FFFF"))
        }
    }

    private fun validateChoice(btn: Button) {
        val selected = btn.text.toString().toInt()
        optionButtons.forEach { it.isEnabled = false }

        if (selected == correctN) {
            intScore += 50
            tvScore.text = "XP: $intScore"
            tvResult.text = ">>> SIGNAL LOCKED: SUCCESS"
            tvResult.setTextColor(Color.parseColor("#00FFFF"))
            btn.setBackgroundColor(Color.parseColor("#006666"))
        } else {
            intLives--
            updateLifeIndicator()
            tvResult.text = ">>> FREQUENCY CLASH: ERROR (N=$correctN)"
            tvResult.setTextColor(Color.parseColor("#FF00FF"))
            btn.setBackgroundColor(Color.parseColor("#660066"))
        }

        Handler(Looper.getMainLooper()).postDelayed({
            generateLevel()
        }, 1300)
    }

    private fun updateLifeIndicator() {
        val health = "❤️".repeat(intLives)
        tvLives.text = if (intLives > 0) health else "💀"
    }
}