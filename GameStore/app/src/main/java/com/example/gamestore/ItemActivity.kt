package com.example.gamestore

import android.app.Dialog
import android.content.Intent
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.github.chrisbanes.photoview.PhotoView
import de.hdodenhof.circleimageview.CircleImageView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import android.widget.ProgressBar

class ItemActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var game: Game

    // Отзывы
    private lateinit var reviewsRecyclerView: RecyclerView
    private lateinit var reviewsAdapter: ReviewsAdapter
    private val reviewsList = mutableListOf<Review>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_item)

        dbHelper = DatabaseHelper(this)
        val gameId = intent.getIntExtra("game_id", 1)
        game = dbHelper.getGameById(gameId) ?: run {
            Toast.makeText(this, "Игра не найдена", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Кнопка "Назад"
        val backButton = findViewById<android.widget.ImageView>(R.id.backButton)
        backButton.setOnClickListener { finish() }

        // Название игры
        val nameText = findViewById<TextView>(R.id.detailName)
        nameText.text = game.name

        // Маленькая иконка
        val gameIconSmall = findViewById<CircleImageView>(R.id.gameIconSmall)
        gameIconSmall.setImageResource(game.iconResId)
        gameIconSmall.setOnClickListener { showZoomedImage(game.iconResId) }

        // Рейтинг и отзывы
        val ratingText = findViewById<TextView>(R.id.detailRating)
        ratingText.text = String.format("%.1f ★", game.rating)

        // Кнопка "В корзину"
        val btnAdd = findViewById<Button>(R.id.btnAddToCart)
        btnAdd.setOnClickListener {
            if (dbHelper.addToCart(game.id)) {
                Toast.makeText(this, "${game.name} добавлена в корзину!", Toast.LENGTH_SHORT).show()
            } else {
                Toast.makeText(this, "Ошибка", Toast.LENGTH_SHORT).show()
            }
        }

        // Описание
        val descText = findViewById<TextView>(R.id.detailDesc)
        descText.text = game.description

        setupGenres()
        setupScreenshotsCarousel()
        setupReviews()
    }

    private fun showZoomedImage(imageResId: Int) {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_zoom_image)

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        )

        val zoomImageView = dialog.findViewById<PhotoView>(R.id.zoomImageView)
        zoomImageView.setImageResource(imageResId)

        zoomImageView.setOnClickListener {
            dialog.dismiss()
        }
        dialog.setCanceledOnTouchOutside(true)
        dialog.show()
    }

    private fun getScreenshotsForGame(gameName: String): List<Int> {
        return when (gameName) {
            "Cyberpunk 2077" -> listOf(
                R.drawable.cyberpunk_pic1,
                R.drawable.cyberpunk_pic2,
                R.drawable.cyberpunk_pic3,
                R.drawable.cyberpunk_pic4
            )
            "The Witcher 3" -> listOf(
                R.drawable.witcher_pic1,
                R.drawable.witcher_pic2,
                R.drawable.witcher_pic3,
                R.drawable.witcher_pic4
            )
            "Counter Strike 2" -> listOf(
                R.drawable.cs_pic1,
                R.drawable.cs_pic2,
                R.drawable.cs_pic3,
                R.drawable.cs_pic4
            )
            "Hollow Knight" -> listOf(
                R.drawable.hollow_pic1,
                R.drawable.hollow_pic2,
                R.drawable.hollow_pic3,
                R.drawable.hollow_pic4
            )
            "Elden Ring" -> listOf(
                R.drawable.elden_pic1,
                R.drawable.elden_pic2,
                R.drawable.elden_pic3,
                R.drawable.elden_pic4
            )
            "Arc Raiders" -> listOf(
                R.drawable.arc_pic1,
                R.drawable.arc_pic2,
                R.drawable.arc_pic3,
                R.drawable.arc_pic4
            )
            "ARK Survival Ascended" -> listOf(
                R.drawable.ark_pic1,
                R.drawable.ark_pic2,
                R.drawable.ark_pic3,
                R.drawable.ark_pic4
            )
            "Once Human" -> listOf(
                R.drawable.once_pic1,
                R.drawable.once_pic2,
                R.drawable.once_pic3,
                R.drawable.once_pic4
            )
            "Subnautica 2" -> listOf(
                R.drawable.subnautica_1,
                R.drawable.subnautica_pic2,
                R.drawable.subnautica_pic3,
                R.drawable.subnautica_pic4
            )
            else -> listOf(
                R.drawable.screenshot_1,
                R.drawable.screenshot_2,
                R.drawable.screenshot_3,
                R.drawable.screenshot_4
            )
        }
    }

    private fun setupScreenshotsCarousel() {
        val viewPager = findViewById<ViewPager2>(R.id.screenshotsViewPager)
        val screenshots = getScreenshotsForGame(game.name)
        val adapter = ScreenshotsAdapter(screenshots)
        viewPager.adapter = adapter
    }

    // ========== ИСПРАВЛЕННЫЙ МЕТОД ==========
    private fun setupGenres() {
        val genresContainer = findViewById<LinearLayout>(R.id.genresContainer)
        genresContainer.removeAllViews()

        // Берем реальные жанры из базы данных
        val genres = game.genre.split(",").map { it.trim() }

        for (genre in genres) {
            val button = TextView(this)
            button.text = genre
            button.setTextColor(getColor(R.color.text_primary))
            button.setTextSize(16f)
            button.setBackgroundResource(R.drawable.bg_genre_button)
            button.setPadding(32, 14, 32, 14)
            val params = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(0, 0, 12, 0)
            button.layoutParams = params

            button.setOnClickListener {
                android.util.Log.d("ITEM_ACTIVITY", "Клик по жанру: $genre")
                val intent = Intent(this, MainActivity::class.java)
                intent.putExtra("selected_genre", genre)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
            }

            genresContainer.addView(button)
        }
    }
    // ======================================

    private fun setupReviews() {
        reviewsRecyclerView = findViewById(R.id.reviewsRecyclerView)

        reviewsList.addAll(listOf(
            Review("Алексей Кузнецов", "15.05.2026", 5f, "Прекрасная игра! Отличная графика, захватывающий сюжет и приятный геймплей. Рекомендую всем любителям жанра.", 12),
            Review("Егор Лобанов", "04.05.2026", 5f, "Это превосходная программа для создания кода на Python...", 4),
            Review("Анна Смирнова", "01.05.2026", 4f, "Хорошая игра, графика красивая, но немного лагает на старом телефоне.", 7)
        ))

        reviewsAdapter = ReviewsAdapter(reviewsList)
        reviewsRecyclerView.layoutManager = LinearLayoutManager(this)
        reviewsRecyclerView.adapter = reviewsAdapter

        updateRatingStats()

        val btnAddReview = findViewById<Button>(R.id.btnAddReview)
        btnAddReview.setOnClickListener { showAddReviewDialog() }
    }

    private fun updateRatingStats() {
        val total = reviewsList.size
        val avg = if (total > 0) reviewsList.map { it.rating }.average() else game.rating

        findViewById<TextView>(R.id.averageRating).text = String.format("%.1f", avg)
        findViewById<RatingBar>(R.id.averageRatingBar).rating = avg.toFloat()
        findViewById<TextView>(R.id.totalReviews).text = "$total отзывов"

        findViewById<TextView>(R.id.detailRating).text = String.format("%.1f ★", avg)
        findViewById<TextView>(R.id.detailReviewsCount).text = "$total отзывов"

        val starCounts = IntArray(5) { star ->
            reviewsList.count { it.rating.toInt() == 5 - star }
        }

        val starProgressBars = listOf(
            R.id.star5Progress to R.id.star5Percent,
            R.id.star4Progress to R.id.star4Percent,
            R.id.star3Progress to R.id.star3Percent,
            R.id.star2Progress to R.id.star2Percent,
            R.id.star1Progress to R.id.star1Percent
        )

        for (i in 0 until starProgressBars.size) {
            val (progressId, percentId) = starProgressBars[i]
            val count = starCounts[i]
            val percent = if (total > 0) (count * 100 / total) else 0

            val progressBar = findViewById<ProgressBar>(progressId)
            val percentText = findViewById<TextView>(percentId)

            progressBar.progress = percent
            percentText.text = "$percent%"
        }
    }

    private fun showAddReviewDialog() {
        val dialog = Dialog(this)
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog.setContentView(R.layout.dialog_add_review)

        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val ratingBar = dialog.findViewById<RatingBar>(R.id.reviewRatingBar)
        val reviewEditText = dialog.findViewById<EditText>(R.id.reviewEditText)
        val btnCancel = dialog.findViewById<Button>(R.id.btnCancelReview)
        val btnSubmit = dialog.findViewById<Button>(R.id.btnSubmitReview)

        btnCancel.setOnClickListener { dialog.dismiss() }

        btnSubmit.setOnClickListener {
            val rating = ratingBar.rating
            val text = reviewEditText.text.toString()

            if (text.isNotBlank()) {
                val dateFormat = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault())
                val newReview = Review("Вы", dateFormat.format(Date()), rating, text, 0)
                reviewsList.add(0, newReview)
                reviewsAdapter.notifyItemInserted(0)
                updateRatingStats()
                Toast.makeText(this, "Спасибо за отзыв!", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            } else {
                Toast.makeText(this, "Пожалуйста, напишите отзыв", Toast.LENGTH_SHORT).show()
            }
        }

        dialog.show()
    }
}