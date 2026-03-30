package com.example.culinaryassistant.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.culinaryassistant.R
import com.example.culinaryassistant.databinding.ItemRecipeBinding
import com.example.culinaryassistant.models.Recipe

class RecipeAdapter(
    private val recipes: List<Recipe>,
    private val onItemClick: (Recipe) -> Unit
) : RecyclerView.Adapter<RecipeAdapter.RecipeViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecipeViewHolder {
        val binding = ItemRecipeBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return RecipeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: RecipeViewHolder, position: Int) {
        holder.bind(recipes[position])
    }

    override fun getItemCount() = recipes.size

    inner class RecipeViewHolder(
        private val binding: ItemRecipeBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(recipe: Recipe) {
            val context = binding.root.context
            binding.tvRecipeName.text = when (recipe.nameKey) {
                "breakfast" -> context.getString(R.string.recipe_breakfast_name)
                "lunch" -> context.getString(R.string.recipe_lunch_name)
                "dinner" -> context.getString(R.string.recipe_dinner_name)
                else -> recipe.nameKey
            }
            binding.tvRecipeCategory.text = when (recipe.category) {
                "breakfast" -> context.getString(R.string.category_breakfast)
                "lunch" -> context.getString(R.string.category_lunch)
                "dinner" -> context.getString(R.string.category_dinner)
                else -> recipe.category
            }

            binding.root.setOnClickListener {
                onItemClick(recipe)
            }
        }
    }
}