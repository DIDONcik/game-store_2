package com.example.gamestore

import android.os.Bundle
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class CartActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var recyclerView: RecyclerView
    private lateinit var backButton: ImageView
    private lateinit var totalPriceText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cart)

        dbHelper = DatabaseHelper(this)
        recyclerView = findViewById(R.id.cartRecyclerView)
        backButton = findViewById(R.id.backButton)
        totalPriceText = findViewById(R.id.totalPriceText)

        backButton.setOnClickListener {
            finish()
        }

        loadCart()
    }

    override fun onResume() {
        super.onResume()
        loadCart()
    }

    private fun loadCart() {
        val cartGames = dbHelper.getCartGames()

        // Добавляем иконки к играм в корзине
        for (game in cartGames) {
            game.iconResId = getIconForGame(game.name)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = CartAdapter(cartGames) { game ->
            dbHelper.removeFromCart(game.id)
            Toast.makeText(this, "${game.name} удалена из корзины", Toast.LENGTH_SHORT).show()
            loadCart()
        }

        updateTotalPrice(cartGames)
    }

    private fun getIconForGame(gameName: String): Int {
        return when (gameName) {
            "Cyberpunk 2077" -> R.drawable.cyberpunk_2077
            "The Witcher 3" -> R.drawable.the_witcher_3
            "Counter Strike 2" -> R.drawable.cs_2
            "Hollow Knight" -> R.drawable.hollow_knight
            "Elden Ring" -> R.drawable.elden_ring
            "Arc Raiders" -> R.drawable.arc_raiders
            "ARK Survival Ascended" -> R.drawable.ark_survival_ascended
            "Once Human" -> R.drawable.once_human
            "Subnautica 2" -> R.drawable.subnautica_2
            else -> R.drawable.game_placeholder
        }
    }

    private fun updateTotalPrice(games: List<Game>) {
        val total = games.sumOf { it.price }
        totalPriceText.text = "Итого: $total ₽"
    }
}