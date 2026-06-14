package com.example.gamestore

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView
import de.hdodenhof.circleimageview.CircleImageView

class GameAdapter(
    private val gameList: List<Game>,
    private val onItemClick: (Game) -> Unit
) : RecyclerView.Adapter<GameAdapter.GameViewHolder>() {

    inner class GameViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.cardView)
        val iconImage: CircleImageView = itemView.findViewById(R.id.gameIcon)
        val nameText: TextView = itemView.findViewById(R.id.gameName)
        val genreText: TextView = itemView.findViewById(R.id.gameGenre)
        val priceText: TextView = itemView.findViewById(R.id.gamePrice)

        fun bind(game: Game) {
            iconImage.setImageResource(game.iconResId)
            nameText.text = game.name
            genreText.text = game.genre
            priceText.text = "${game.price} ₽"
            cardView.setOnClickListener { onItemClick(game) }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GameViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_game, parent, false)
        return GameViewHolder(view)
    }

    override fun onBindViewHolder(holder: GameViewHolder, position: Int) {
        holder.bind(gameList[position])
    }

    override fun getItemCount(): Int = gameList.size
}