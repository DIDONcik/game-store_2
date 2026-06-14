package com.example.gamestore

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class CartAdapter(
    private val cartItems: List<Game>,
    private val onRemoveClick: (Game) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_cart, parent, false)
        return CartViewHolder(view)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        val game = cartItems[position]
        holder.bind(game, onRemoveClick)
    }

    override fun getItemCount(): Int = cartItems.size

    inner class CartViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val gameImage: ImageView = itemView.findViewById(R.id.cartGameImage)
        private val gameName: TextView = itemView.findViewById(R.id.cartGameName)
        private val gamePrice: TextView = itemView.findViewById(R.id.cartGamePrice)
        private val btnRemove: Button = itemView.findViewById(R.id.btnRemoveFromCart)

        fun bind(game: Game, onRemoveClick: (Game) -> Unit) {
            gameImage.setImageResource(game.iconResId)
            gameName.text = game.name
            gamePrice.text = "${game.price} ₽"

            btnRemove.setOnClickListener {
                onRemoveClick(game)
            }
        }
    }
}