package com.example.gamestore

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.tabs.TabLayout

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var gamesRecyclerView: RecyclerView
    private lateinit var searchEditText: EditText
    private lateinit var tabLayout: TabLayout
    private lateinit var fabCart: FloatingActionButton

    private lateinit var viewPager: ViewPager2
    private lateinit var carouselAdapter: CarouselAdapter
    private val carouselItems = mutableListOf<CarouselItem>()
    private var currentPage = 0
    private val handler = Handler(Looper.getMainLooper())
    private val autoScrollRunnable = object : Runnable {
        override fun run() {
            if (carouselItems.isNotEmpty()) {
                currentPage = (currentPage + 1) % carouselItems.size
                viewPager.setCurrentItem(currentPage, true)
                handler.postDelayed(this, 3000)
            }
        }
    }

    private lateinit var titleRecommended: TextView
    private lateinit var titlePopular: TextView

    private var allGames = listOf<Game>()
    private var currentTab = "Рекомендуем"
    private var categoriesAdapter: CategoriesAdapter? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        gamesRecyclerView = findViewById(R.id.popularGamesRecyclerView)
        searchEditText = findViewById(R.id.searchEditText)
        tabLayout = findViewById(R.id.tabLayout)
        fabCart = findViewById(R.id.fabCart)
        viewPager = findViewById(R.id.viewPager)

        titleRecommended = findViewById(R.id.titleRecommended)
        titlePopular = findViewById(R.id.titlePopular)

        setupTabs()
        setupCarousel()
        loadGames()

        setupSearch()

        fabCart.setOnClickListener {
            startActivity(Intent(this, CartActivity::class.java))
        }

        // Обрабатываем жанр из intent
        handleGenreIntent(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        android.util.Log.d("MAIN_ACTIVITY", "onNewIntent вызван")
        handleGenreIntent(intent)
    }

    private fun handleGenreIntent(intent: Intent) {
        val selectedGenre = intent.getStringExtra("selected_genre")
        if (selectedGenre != null) {
            android.util.Log.d("MAIN_ACTIVITY", "Получен жанр: $selectedGenre")
            // Переключаемся на вкладку "Категории" (теперь индекс 3, так как вкладок 4)
            tabLayout.getTabAt(3)?.select()
            Handler(Looper.getMainLooper()).postDelayed({
                filterGamesByGenre(selectedGenre)
            }, 200)
            intent.removeExtra("selected_genre")
        }
    }

    private fun setupTabs() {
        val tabs = listOf("Рекомендуем", "Лучшее", "Бесплатные", "Категории")  // Убрали "Детям"
        tabs.forEach { tabLayout.addTab(tabLayout.newTab().setText(it)) }

        tabLayout.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab?) {
                currentTab = tab?.text.toString()

                when (currentTab) {
                    "Рекомендуем" -> {
                        viewPager.visibility = View.VISIBLE
                        titleRecommended.visibility = View.VISIBLE
                        titlePopular.visibility = View.VISIBLE
                        val params = gamesRecyclerView.layoutParams as ViewGroup.MarginLayoutParams
                        params.topMargin = 0
                        gamesRecyclerView.layoutParams = params
                        filterGames()
                    }
                    "Категории" -> {
                        viewPager.visibility = View.GONE
                        titleRecommended.visibility = View.GONE
                        titlePopular.visibility = View.GONE
                        val params = gamesRecyclerView.layoutParams as ViewGroup.MarginLayoutParams
                        params.topMargin = 60
                        gamesRecyclerView.layoutParams = params
                        showCategoriesTab()
                    }
                    else -> {
                        viewPager.visibility = View.GONE
                        titleRecommended.visibility = View.GONE
                        titlePopular.visibility = View.GONE
                        val params = gamesRecyclerView.layoutParams as ViewGroup.MarginLayoutParams
                        params.topMargin = 60
                        gamesRecyclerView.layoutParams = params
                        filterGames()
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab?) {}
            override fun onTabReselected(tab: TabLayout.Tab?) {}
        })
    }

    private fun showCategoriesTab() {
        allGames = dbHelper.getAllGames()

        val allGenres = allGames.flatMap { game ->
            game.genre.split(",").map { it.trim() }
        }.distinct().sorted()

        android.util.Log.d("CATEGORIES_DEBUG", "Найдено уникальных жанров: ${allGenres.size}")
        android.util.Log.d("CATEGORIES_DEBUG", "Список жанров: $allGenres")

        gamesRecyclerView.layoutManager = LinearLayoutManager(this)
        gamesRecyclerView.visibility = View.VISIBLE

        categoriesAdapter = CategoriesAdapter(allGenres) { selectedGenre ->
            android.util.Log.e("CATEGORIES_DEBUG", "!!! КОЛБЭК ВЫЗВАН !!! Жанр: $selectedGenre")
            filterGamesByGenre(selectedGenre)
        }
        gamesRecyclerView.adapter = categoriesAdapter

        android.util.Log.d("CATEGORIES_DEBUG", "Adapter установлен: ${categoriesAdapter != null}")
        android.util.Log.d("CATEGORIES_DEBUG", "itemCount = ${categoriesAdapter?.itemCount}")
    }

    private fun filterGamesByGenre(genre: String) {
        android.util.Log.e("MAIN_ACTIVITY", "=== filterGamesByGenre ===")
        android.util.Log.e("MAIN_ACTIVITY", "Жанр: $genre")
        android.util.Log.e("MAIN_ACTIVITY", "Всего игр: ${allGames.size}")

        val filtered = allGames.filter { game ->
            val gameGenres = game.genre.split(",").map { it.trim() }
            val matches = gameGenres.contains(genre)
            if (matches) {
                android.util.Log.d("MAIN_ACTIVITY", "✅ ${game.name} подходит")
            }
            matches
        }

        android.util.Log.e("MAIN_ACTIVITY", "Найдено игр: ${filtered.size}")

        viewPager.visibility = View.GONE
        titleRecommended.visibility = View.GONE
        titlePopular.visibility = View.GONE

        if (filtered.isEmpty()) {
            Toast.makeText(this, "Нет игр в жанре $genre", Toast.LENGTH_LONG).show()
            gamesRecyclerView.adapter = null
            return
        }

        gamesRecyclerView.layoutManager = LinearLayoutManager(this)
        // Убираем установку layoutParams, так как теперь RecyclerView внутри ScrollView
        gamesRecyclerView.adapter = GameAdapter(filtered) { game ->
            val intent = Intent(this, ItemActivity::class.java)
            intent.putExtra("game_id", game.id)
            startActivity(intent)
        }
    }

    private fun setupSearch() {
        searchEditText.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, after: Int) {
                if (currentTab != "Категории") {
                    filterGames()
                }
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun loadGames() {
        val games = dbHelper.getAllGames()
        allGames = games
        filterGames()
    }

    private fun filterGames() {
        if (currentTab == "Категории") {
            showCategoriesTab()
            return
        }

        val query = searchEditText.text.toString().lowercase()

        val filtered = allGames.filter { game ->
            val matchesSearch = query.isEmpty() || game.name.lowercase().contains(query)
            val matchesTab = when (currentTab) {
                "Рекомендуем" -> true
                "Лучшее" -> game.rating >= 4.7
                "Бесплатные" -> game.price == 0
                else -> true
            }
            matchesSearch && matchesTab
        }

        gamesRecyclerView.layoutManager = LinearLayoutManager(this)
        gamesRecyclerView.adapter = GameAdapter(filtered) { game ->
            val intent = Intent(this, ItemActivity::class.java)
            intent.putExtra("game_id", game.id)
            startActivity(intent)
        }
    }

    private fun setupCarousel() {
        carouselItems.clear()

        carouselItems.addAll(listOf(
            CarouselItem("Arc Raiders", "Шутер", "4.7 ★", "Скоро", R.drawable.arc_raiders),
            CarouselItem("ARK Survival Ascended", "Выживание", "4.5 ★", "Популярное", R.drawable.ark_survival_ascended),
            CarouselItem("Once Human", "Открытый мир", "4.3 ★", "Новинка", R.drawable.once_human),
            CarouselItem("Subnautica 2", "Приключения", "4.8 ★", "Топ", R.drawable.subnautica_2)
        ))

        carouselAdapter = CarouselAdapter(carouselItems) { item ->
            val game = allGames.find { it.name == item.name }
            if (game != null) {
                val intent = Intent(this, ItemActivity::class.java)
                intent.putExtra("game_id", game.id)
                startActivity(intent)
            } else {
                Toast.makeText(this, "Игра не найдена", Toast.LENGTH_SHORT).show()
            }
        }
        viewPager.adapter = carouselAdapter

        handler.postDelayed(autoScrollRunnable, 3000)

        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                currentPage = position
                handler.removeCallbacks(autoScrollRunnable)
                handler.postDelayed(autoScrollRunnable, 3000)
            }
        })
    }

    override fun onBackPressed() {
        if (currentTab == "Категории" && gamesRecyclerView.adapter !is CategoriesAdapter) {
            showCategoriesTab()
            titlePopular.text = "🔥 Популярное"

        } else {
            super.onBackPressed()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        handler.removeCallbacks(autoScrollRunnable)
    }
}