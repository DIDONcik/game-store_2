package com.example.gamestore

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "game_store.db"
        private const val DATABASE_VERSION = 2  // Увеличьте версию, чтобы пересоздать БД

        const val TABLE_GAMES = "games"
        const val COL_ID = "id"
        const val COL_NAME = "name"
        const val COL_GENRE = "genre"
        const val COL_PRICE = "price"
        const val COL_DESC = "description"

        const val TABLE_CART = "cart"
        const val CART_ID = "id"
        const val CART_GAME_ID = "game_id"
    }

    override fun onCreate(db: SQLiteDatabase) {
        val createGamesTable = """
            CREATE TABLE $TABLE_GAMES (
                $COL_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_NAME TEXT NOT NULL,
                $COL_GENRE TEXT NOT NULL,
                $COL_PRICE INTEGER NOT NULL,
                $COL_DESC TEXT NOT NULL,
                rating REAL DEFAULT 4.0
            )
        """.trimIndent()
        db.execSQL(createGamesTable)

        val createCartTable = """
            CREATE TABLE $TABLE_CART (
                $CART_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $CART_GAME_ID INTEGER NOT NULL,
                FOREIGN KEY($CART_GAME_ID) REFERENCES $TABLE_GAMES($COL_ID) ON DELETE CASCADE
            )
        """.trimIndent()
        db.execSQL(createCartTable)

        insertSampleGames(db)
    }

    private fun insertSampleGames(db: SQLiteDatabase) {
        val games = listOf(
            Game(1, "Cyberpunk 2077", "Киберпанк, RPG, Открытый мир", 1999, "Откройте для себя историю в мире будущего.", 4.8, R.drawable.cyberpunk_2077),
            Game(2, "The Witcher 3", "RPG, Открытый мир, Фэнтези", 899, "Станьте ведьмаком Геральтом.", 4.9, R.drawable.the_witcher_3),
            Game(3, "Counter Strike 2", "Шутер, Мультиплеер", 0, "Легендарный командный шутер. Бесплатно!", 4.5, R.drawable.cs_2),
            Game(4, "Hollow Knight", "Metroidvania, Платформер, Приключения", 499, "Красивый платформер-приключение.", 4.7, R.drawable.hollow_knight),
            Game(5, "Elden Ring", "Action RPG, Открытый мир, Тёмное фэнтези", 3499, "Сложнейшая RPG от создателей Dark Souls.", 4.9, R.drawable.elden_ring),
            Game(6, "Arc Raiders", "Шутер, Кооператив, Sci-fi", 0, "Кооперативный шутер от Embark Studios.", 4.7, R.drawable.arc_raiders),
            Game(7, "ARK Survival Ascended", "Выживание, Открытый мир, Крафтинг", 1499, "Обновленная версия ARK.", 4.5, R.drawable.ark_survival_ascended),
            Game(8, "Once Human", "Открытый мир, Выживание, Хоррор", 0, "Постапокалиптическая бесплатная игра.", 4.3, R.drawable.once_human),
            Game(9, "Subnautica 2", "Приключения, Выживание, Подводный мир", 1999, "Подводное приключение.", 4.8, R.drawable.subnautica_2)
        )

        for (game in games) {
            val values = ContentValues().apply {
                put(COL_ID, game.id)
                put(COL_NAME, game.name)
                put(COL_GENRE, game.genre)
                put(COL_PRICE, game.price)
                put(COL_DESC, game.description)
                put("rating", game.rating)
            }
            db.insert(TABLE_GAMES, null, values)
        }
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS $TABLE_GAMES")
        db.execSQL("DROP TABLE IF EXISTS $TABLE_CART")
        onCreate(db)
    }

    fun getAllGames(): List<Game> {
        val list = mutableListOf<Game>()
        val db = readableDatabase
        val cursor = db.query(TABLE_GAMES, null, null, null, null, null, null)

        while (cursor.moveToNext()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME))

            val iconResId = when (name) {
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

            list.add(Game(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                name,
                cursor.getString(cursor.getColumnIndexOrThrow(COL_GENRE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRICE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                cursor.getDouble(cursor.getColumnIndexOrThrow("rating")),
                iconResId
            ))
        }
        cursor.close()
        db.close()
        return list
    }

    fun getGameById(id: Int): Game? {
        val db = readableDatabase
        val cursor = db.query(TABLE_GAMES, null, "$COL_ID=?", arrayOf(id.toString()), null, null, null)
        var game: Game? = null

        if (cursor.moveToFirst()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME))

            val iconResId = when (name) {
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

            game = Game(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                name,
                cursor.getString(cursor.getColumnIndexOrThrow(COL_GENRE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRICE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                cursor.getDouble(cursor.getColumnIndexOrThrow("rating")),
                iconResId
            )
        }
        cursor.close()
        db.close()
        return game
    }

    fun addToCart(gameId: Int): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply { put(CART_GAME_ID, gameId) }
        val result = db.insert(TABLE_CART, null, values)
        db.close()
        return result != -1L
    }

    fun getCartGames(): List<Game> {
        val list = mutableListOf<Game>()
        val db = readableDatabase
        val query = """
        SELECT g.* FROM $TABLE_GAMES g
        INNER JOIN $TABLE_CART c ON g.$COL_ID = c.$CART_GAME_ID
    """.trimIndent()
        val cursor = db.rawQuery(query, null)
        while (cursor.moveToNext()) {
            val name = cursor.getString(cursor.getColumnIndexOrThrow(COL_NAME))
            val iconResId = when (name) {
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

            list.add(Game(
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_ID)),
                name,
                cursor.getString(cursor.getColumnIndexOrThrow(COL_GENRE)),
                cursor.getInt(cursor.getColumnIndexOrThrow(COL_PRICE)),
                cursor.getString(cursor.getColumnIndexOrThrow(COL_DESC)),
                cursor.getDouble(cursor.getColumnIndexOrThrow("rating")),
                iconResId
            ))
        }
        cursor.close()
        db.close()
        return list
    }

    fun removeFromCart(gameId: Int): Boolean {
        val db = writableDatabase
        val deleted = db.delete(TABLE_CART, "$CART_GAME_ID=?", arrayOf(gameId.toString()))
        db.close()
        return deleted > 0
    }

    fun addGame(game: Game): Boolean {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_NAME, game.name)
            put(COL_GENRE, game.genre)
            put(COL_PRICE, game.price)
            put(COL_DESC, game.description)
            put("rating", game.rating)
        }
        val result = db.insert(TABLE_GAMES, null, values)
        db.close()
        return result != -1L
    }
}