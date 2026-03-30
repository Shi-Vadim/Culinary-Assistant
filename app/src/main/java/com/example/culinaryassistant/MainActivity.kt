package com.example.culinaryassistant

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.culinaryassistant.databinding.ActivityMainBinding
import com.example.culinaryassistant.utils.LocaleHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var mediaPlayer: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val savedLanguage = prefs.getString("language", "ru")
        LocaleHelper.applyLanguage(this, savedLanguage ?: "ru")

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        playStartSound()

        binding.btnViewRecipes.setOnClickListener {
            playClickSound()
            startActivity(Intent(this, RecipeListActivity::class.java))
        }

        binding.btnLanguageRu.setOnClickListener { setAppLanguage("ru") }
        binding.btnLanguageEn.setOnClickListener { setAppLanguage("en") }
        binding.btnLanguageDe.setOnClickListener { setAppLanguage("de") }
    }

    private fun setAppLanguage(languageCode: String) {
        val currentLang = LocaleHelper.getCurrentLanguage(this)
        if (currentLang == languageCode) {
            Toast.makeText(this, getString(R.string.language_already_selected), Toast.LENGTH_SHORT).show()
            return
        }

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        prefs.edit().putString("language", languageCode).apply()

        LocaleHelper.applyLanguage(this, languageCode)
        recreate()
    }

    private fun playStartSound() {
        try {
            mediaPlayer = MediaPlayer.create(this, R.raw.app_start)
            mediaPlayer?.start()
            mediaPlayer?.setOnCompletionListener { it.release() }
        } catch (e: Exception) { e.printStackTrace() }
    }

    private fun playClickSound() {
        try {
            val clickPlayer = MediaPlayer.create(this, R.raw.click_sound)
            clickPlayer.start()
            clickPlayer.setOnCompletionListener { it.release() }
        } catch (e: Exception) { e.printStackTrace() }
    }

    override fun onDestroy() {
        mediaPlayer?.release()
        super.onDestroy()
    }
}