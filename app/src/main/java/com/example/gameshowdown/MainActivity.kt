package com.example.gameshowdown

import android.os.Bundle
import android.view.animation.AnimationUtils
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var etPlayerName: EditText
    private lateinit var tvWelcome: TextView
    private lateinit var tvStats: TextView
    private lateinit var tvComputerChoice: TextView
    private lateinit var tvResult: TextView
    private lateinit var btnRock: Button
    private lateinit var btnPaper: Button
    private lateinit var btnScissors: Button
    private lateinit var btnSaveName: Button
    private lateinit var btnResetStats: Button

    private val choices = listOf("Rock", "Paper", "Scissors")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etPlayerName = findViewById(R.id.etPlayerName)
        tvWelcome = findViewById(R.id.tvWelcome)
        tvStats = findViewById(R.id.tvStats)
        tvComputerChoice = findViewById(R.id.tvComputerChoice)
        tvResult = findViewById(R.id.tvResult)
        btnRock = findViewById(R.id.btnRock)
        btnPaper = findViewById(R.id.btnPaper)
        btnScissors = findViewById(R.id.btnScissors)
        btnSaveName = findViewById(R.id.btnSaveName)
        btnResetStats = findViewById(R.id.btnResetStats)

        loadPlayerName()
        updateStats()

        btnSaveName.setOnClickListener {
            savePlayerName()
        }

        btnRock.setOnClickListener {
            animateButton(btnRock)
            playGame("Rock")
        }

        btnPaper.setOnClickListener {
            animateButton(btnPaper)
            playGame("Paper")
        }

        btnScissors.setOnClickListener {
            animateButton(btnScissors)
            playGame("Scissors")
        }

        btnResetStats.setOnClickListener {
            val prefs = getSharedPreferences("GameStats", MODE_PRIVATE)
            prefs.edit()
                .putInt("wins", 0)
                .putInt("losses", 0)
                .putInt("draws", 0)
                .putInt("played", 0)
                .apply()

            tvComputerChoice.text = "Computer chose: -"
            tvResult.text = "Stats reset!"
            animateResult()
            updateStats()
        }
    }

    private fun savePlayerName() {
        val name = etPlayerName.text.toString().trim()

        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter your name.", Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("GameStats", MODE_PRIVATE)
        prefs.edit().putString("player_name", name).apply()

        tvWelcome.text = "Welcome, $name!"
        Toast.makeText(this, "Name saved.", Toast.LENGTH_SHORT).show()
    }

    private fun loadPlayerName() {
        val prefs = getSharedPreferences("GameStats", MODE_PRIVATE)
        val name = prefs.getString("player_name", "")

        if (!name.isNullOrEmpty()) {
            etPlayerName.setText(name)
            tvWelcome.text = "Welcome, $name!"
        } else {
            tvWelcome.text = "Welcome, Player!"
        }
    }

    private fun playGame(playerChoice: String) {
        val computerChoice = choices.random()
        tvComputerChoice.text = "Computer chose: $computerChoice"

        val prefs = getSharedPreferences("GameStats", MODE_PRIVATE)
        var wins = prefs.getInt("wins", 0)
        var losses = prefs.getInt("losses", 0)
        var draws = prefs.getInt("draws", 0)
        var played = prefs.getInt("played", 0)

        val result: String

        if (playerChoice == computerChoice) {
            draws++
            result = "Draw!"
        } else if (
            (playerChoice == "Rock" && computerChoice == "Scissors") ||
            (playerChoice == "Paper" && computerChoice == "Rock") ||
            (playerChoice == "Scissors" && computerChoice == "Paper")
        ) {
            wins++
            result = "You win!"
        } else {
            losses++
            result = "You lose!"
        }

        played++

        prefs.edit()
            .putInt("wins", wins)
            .putInt("losses", losses)
            .putInt("draws", draws)
            .putInt("played", played)
            .apply()

        tvResult.text = result
        animateResult()
        updateStats()
    }

    private fun updateStats() {
        val prefs = getSharedPreferences("GameStats", MODE_PRIVATE)
        val wins = prefs.getInt("wins", 0)
        val losses = prefs.getInt("losses", 0)
        val draws = prefs.getInt("draws", 0)
        val played = prefs.getInt("played", 0)

        tvStats.text = "Wins: $wins | Losses: $losses | Draws: $draws | Played: $played"
    }

    private fun animateButton(button: Button) {
        val bounce = AnimationUtils.loadAnimation(this, R.anim.bounce)
        button.startAnimation(bounce)
    }

    private fun animateResult() {
        val fade = AnimationUtils.loadAnimation(this, R.anim.fade_in)
        tvResult.startAnimation(fade)
        tvComputerChoice.startAnimation(fade)
    }
}