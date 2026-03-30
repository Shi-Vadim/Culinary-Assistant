package com.example.culinaryassistant

import android.content.Intent
import android.media.MediaPlayer
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.culinaryassistant.adapters.RecipeAdapter
import com.example.culinaryassistant.databinding.ActivityRecipeListBinding
import com.example.culinaryassistant.models.Recipe
import com.example.culinaryassistant.utils.LocaleHelper

class RecipeListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecipeListBinding
    private val allRecipes = mutableListOf<Recipe>()
    private var currentFilter = "all"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("settings", MODE_PRIVATE)
        val savedLanguage = prefs.getString("language", "ru")
        LocaleHelper.applyLanguage(this, savedLanguage ?: "ru")

        binding = ActivityRecipeListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        createRecipes()
        setupRecyclerView()
        setupFilterButtons()
    }

    private fun createRecipes() {
        allRecipes.add(Recipe(1, "breakfast", "breakfast",
            "recipe_breakfast_ingredients", "recipe_breakfast_steps",
            "https://www.youtube.com/shorts/TC8CcjN9gcM"))

        allRecipes.add(Recipe(2, "lunch", "lunch",
            "recipe_lunch_ingredients", "recipe_lunch_steps",
            "https://www.youtube.com/shorts/2KIRDDCj6Vc"))

        allRecipes.add(Recipe(3, "dinner", "dinner",
            "recipe_dinner_ingredients", "recipe_dinner_steps",
            "https://www.youtube.com/shorts/hAytI5v6VEU"))
    }

    private fun setupRecyclerView() {
        val adapter = RecipeAdapter(allRecipes) { recipe ->
            playClickSound()
            val intent = Intent(this, RecipeDetailActivity::class.java).putExtra("recipe_id", recipe.id)
            startActivity(intent)
        }
        binding.recyclerViewRecipes.apply {
            layoutManager = LinearLayoutManager(this@RecipeListActivity)
            this.adapter = adapter
        }
    }

    private fun setupFilterButtons() {
        binding.btnFilterAll.setOnClickListener { currentFilter = "all"; updateFilter(); playClickSound() }
        binding.btnFilterBreakfast.setOnClickListener { currentFilter = "breakfast"; updateFilter(); playClickSound() }
        binding.btnFilterLunch.setOnClickListener { currentFilter = "lunch"; updateFilter(); playClickSound() }
        binding.btnFilterDinner.setOnClickListener { currentFilter = "dinner"; updateFilter(); playClickSound() }
    }

    private fun updateFilter() {
        val filtered = when (currentFilter) {
            "breakfast" -> allRecipes.filter { it.category == "breakfast" }
            "lunch" -> allRecipes.filter { it.category == "lunch" }
            "dinner" -> allRecipes.filter { it.category == "dinner" }
            else -> allRecipes
        }
        binding.recyclerViewRecipes.adapter = RecipeAdapter(filtered) { recipe ->
            playClickSound()
            startActivity(Intent(this, RecipeDetailActivity::class.java).putExtra("recipe_id", recipe.id))
        }
        if (filtered.isEmpty()) Toast.makeText(this, getString(R.string.no_recipes), Toast.LENGTH_SHORT).show()
    }

    private fun playClickSound() {
        try {
            MediaPlayer.create(this, R.raw.click_sound).apply { start(); setOnCompletionListener { release() } }
        } catch (e: Exception) { e.printStackTrace() }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }
}