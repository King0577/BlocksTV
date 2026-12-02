package com.king.blockstv

import android.content.Context
import org.json.JSONException
import org.json.JSONObject

internal data class GameSave(
    val startLevel: Int,
    val score: Int,
    val lines: Int,
    val piece: GameEngine.Piece,
    val nextType: Int,
    val board: String
)

internal class GameStore(context: Context) {
    private val preferences = context.getSharedPreferences("game_progress", Context.MODE_PRIVATE)

    val bestScore: Int
        get() = preferences.getInt("best_score", 0)

    fun save(engine: GameEngine) {
        if (engine.gameOver) {
            preferences.edit()
                .putInt("best_score", maxOf(bestScore, engine.score))
                .remove("saved_game")
                .apply()
            return
        }

        val save = engine.save()
        val json = JSONObject()
            .put("version", 1)
            .put("startLevel", save.startLevel)
            .put("score", save.score)
            .put("lines", save.lines)
            .put("type", save.piece.type)
            .put("rotation", save.piece.rotation)
            .put("x", save.piece.x)
            .put("y", save.piece.y)
            .put("nextType", save.nextType)
            .put("board", save.board)
        preferences.edit().putString("saved_game", json.toString()).apply()
    }

    fun restore(): GameSave? {
        val json = preferences.getString("saved_game", null) ?: return null
        return try {
            val data = JSONObject(json)
            if (data.getInt("version") != 1) return null
            GameSave(
                data.getInt("startLevel"), data.getInt("score"), data.getInt("lines"),
                GameEngine.Piece(
                    data.getInt("type"), data.getInt("rotation"), data.getInt("x"), data.getInt("y")
                ),
                data.getInt("nextType"), data.getString("board")
            )
        } catch (_: JSONException) {
            null
        }
    }
}
