package com.example.gamestore

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

data class CarouselItem(
    val name: String,
    val genre: String,
    val rating: String,
    val badge: String? = null,
    val imageResId: Int = R.drawable.arc_raiders  // ← убираем game_placeholder
)

class CarouselAdapter(
    private val items: List<CarouselItem>,
    private val onItemClick: (CarouselItem) -> Unit
) : RecyclerView.Adapter<CarouselAdapter.CarouselViewHolder>() {

    class CarouselViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val gameImage: ImageView = itemView.findViewById(R.id.gameImage)
        val gameName: TextView = itemView.findViewById(R.id.gameName)
        val gameGenre: TextView = itemView.findViewById(R.id.gameGenre)
        val gameRating: TextView = itemView.findViewById(R.id.gameRating)
        val gameBadge: TextView = itemView.findViewById(R.id.gameBadge)

        fun bind(item: CarouselItem, onClick: (CarouselItem) -> Unit) {
            gameImage.setImageResource(item.imageResId)
            gameName.text = item.name
            gameGenre.text = item.genre
            gameRating.text = item.rating
            if (item.badge != null) {
                gameBadge.text = item.badge
                gameBadge.visibility = View.VISIBLE
            } else {
                gameBadge.visibility = View.GONE
            }
            itemView.setOnClickListener { onClick(item) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CarouselViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_carousel, parent, false)
        return CarouselViewHolder(view)
    }

    override fun onBindViewHolder(holder: CarouselViewHolder, position: Int) {
        holder.bind(items[position], onItemClick)
    }

    override fun getItemCount(): Int = items.size
}