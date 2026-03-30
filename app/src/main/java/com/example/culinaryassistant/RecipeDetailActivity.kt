package com.example.culinaryassistant

import android.content.Intent
import android.media.MediaPlayer
import android.net.Uri
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.culinaryassistant.databinding.ActivityRecipeDetailBinding
import com.example.culinaryassistant.models.Recipe
import com.example.culinaryassistant.utils.LocaleHelper
import java.util.Locale

class RecipeDetailActivity : AppCompatActivity(), TextToSpeech.OnInitListener {

    private lateinit var binding: ActivityRecipeDetailBinding
    private lateinit var recipe: Recipe
    private var tts: TextToSpeech? = null
    private var isTtsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val savedLanguage = prefs.getString("language", "ru")
        LocaleHelper.applyLanguage(this, savedLanguage ?: "ru")

        binding = ActivityRecipeDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        val recipeId = intent.getIntExtra("recipe_id", 1)
        recipe = when (recipeId) {
            1 -> Recipe(1, "breakfast", "breakfast", "recipe_breakfast_ingredients", "recipe_breakfast_steps", "https://www.youtube.com/watch?v=YOUR_VIDEO_ID_BREAKFAST")
            2 -> Recipe(2, "lunch", "lunch", "recipe_lunch_ingredients", "recipe_lunch_steps", "https://www.youtube.com/watch?v=YOUR_VIDEO_ID_LUNCH")
            else -> Recipe(3, "dinner", "dinner", "recipe_dinner_ingredients", "recipe_dinner_steps", "https://www.youtube.com/watch?v=YOUR_VIDEO_ID_DINNER")
        }

        tts = TextToSpeech(this, this)

        displayRecipe()
        setupButtons()
    }

    private fun displayRecipe() {
        binding.tvRecipeName.text = when (recipe.nameKey) {
            "breakfast" -> getString(R.string.recipe_breakfast_name)
            "lunch" -> getString(R.string.recipe_lunch_name)
            else -> getString(R.string.recipe_dinner_name)
        }
        binding.tvCategory.text = when (recipe.category) {
            "breakfast" -> getString(R.string.category_breakfast)
            "lunch" -> getString(R.string.category_lunch)
            else -> getString(R.string.category_dinner)
        }
        binding.tvIngredients.text = when (recipe.ingredientsKey) {
            "recipe_breakfast_ingredients" -> getString(R.string.recipe_breakfast_ingredients)
            "recipe_lunch_ingredients" -> getString(R.string.recipe_lunch_ingredients)
            else -> getString(R.string.recipe_dinner_ingredients)
        }
        binding.tvSteps.text = when (recipe.stepsKey) {
            "recipe_breakfast_steps" -> getString(R.string.recipe_breakfast_steps)
            "recipe_lunch_steps" -> getString(R.string.recipe_lunch_steps)
            else -> getString(R.string.recipe_dinner_steps)
        }
    }

    private fun setupButtons() {
        binding.btnPlayAudio.setOnClickListener { playRecipeAudio() }
        binding.btnWatchVideo.setOnClickListener {
            playClickSound()
            recipe.videoUrl?.let {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(it)))
            } ?: Toast.makeText(this, getString(R.string.video_not_available), Toast.LENGTH_SHORT).show()
        }
    }

    private fun playRecipeAudio() {
        if (!isTtsReady) {
            Toast.makeText(this, getString(R.string.tts_not_ready), Toast.LENGTH_SHORT).show()
            return
        }

        val recipeText = buildString {
            append(getString(R.string.recipe_audio_intro))
            append("\n\n")
            append(getString(R.string.ingredients_title))
            append("\n")
            append(binding.tvIngredients.text)
            append("\n\n")
            append(getString(R.string.steps_title))
            append("\n")
            append(binding.tvSteps.text)
        }

        tts?.speak(recipeText, TextToSpeech.QUEUE_FLUSH, null, null)
    }

    override fun onInit(status: Int) {
        if (status == TextToSpeech.SUCCESS) {
            val lang = LocaleHelper.getCurrentLanguage(this)
            val locale = when (lang) {
                "ru" -> Locale("ru")
                "de" -> Locale("de")
                else -> Locale.US
            }
            if (tts?.setLanguage(locale) == TextToSpeech.LANG_MISSING_DATA) {
                tts?.setLanguage(Locale.US)
                Toast.makeText(this, getString(R.string.tts_lang_not_supported), Toast.LENGTH_SHORT).show()
            }
            isTtsReady = true
        } else {
            Toast.makeText(this, getString(R.string.tts_init_failed), Toast.LENGTH_SHORT).show()
        }
    }

    private fun playClickSound() {
        try {
            MediaPlayer.create(this, R.raw.click_sound).apply { start(); setOnCompletionListener { release() } }
        } catch (e: Exception) { e.printStackTrace() }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}