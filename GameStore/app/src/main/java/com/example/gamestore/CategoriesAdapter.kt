package com.example.gamestore

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class CategoriesAdapter(
    private val categories: List<String>,
    private val onCategoryClick: (String) -> Unit
) : RecyclerView.Adapter<CategoriesAdapter.CategoryViewHolder>() {

    inner class CategoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val categoryText: TextView = itemView.findViewById(R.id.categoryText)

        fun bind(category: String) {
            categoryText.text = category
            android.util.Log.d("CATEGORIES_ADAPTER", "Привязка: $category, текст установлен: ${categoryText.text}")
            cardView.setOnClickListener {
                android.util.Log.d("CATEGORIES_ADAPTER", "!!! КЛИК ПО КАРТОЧКЕ !!! Жанр: $category")
                onCategoryClick(category)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_category, parent, false)
        return CategoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoryViewHolder, position: Int) {
        val category = categories[position]
        android.util.Log.d("CATEGORIES_ADAPTER", "=== ПРИВЯЗКА ЖАНРА ===")
        android.util.Log.d("CATEGORIES_ADAPTER", "Позиция: $position, Жанр: $category")
        android.util.Log.d("CATEGORIES_ADAPTER", "TextView текст: ${holder.categoryText.text}")
        holder.bind(category)
    }

    override fun getItemCount(): Int {
        android.util.Log.d("CATEGORIES_ADAPTER", "getItemCount = ${categories.size}")
        return categories.size
    }
}