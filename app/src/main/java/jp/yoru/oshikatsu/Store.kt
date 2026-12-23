package jp.yoru.oshikatsu

import android.content.Context
import android.content.SharedPreferences

/** 📁 端末内保存: お気に入り / 記念日 / メモ / APIキー。外部送信はしない。 */
class Store(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("oshikatsu", Context.MODE_PRIVATE)

    fun apiKey(): String = prefs.getString("api_key", "") ?: ""
    fun saveApiKey(key: String) { prefs.edit().putString("api_key", key.trim()).apply() }
    fun clearApiKey() { prefs.edit().remove("api_key").apply() }

    fun favorites(): List<VtuberChannel> {
        val raw = prefs.getString("favorites", "[]") ?: "[]"
        return HolodexParser.parseChannels(raw)
    }
    fun isFavorite(id: String): Boolean = favorites().any { it.id == id }
    fun toggleFavorite(ch: VtuberChannel): Boolean {
        val list = favorites().toMutableList()
        val exists = list.any { it.id == ch.id }
        if (exists) list.removeAll { it.id == ch.id } else list.add(ch)
        val json = list.joinToString(",", "[", "]") { c ->
            "{\"id\":\"${MiniJson.escape(c.id)}\",\"name\":\"${MiniJson.escape(c.name)}\",\"english_name\":\"${MiniJson.escape(c.englishName)}\",\"org\":\"${MiniJson.escape(c.org)}\",\"subscriber_count\":${c.subscriberCount},\"video_count\":${c.videoCount},\"view_count\":${c.viewCount}}"
        }
        prefs.edit().putString("favorites", json).apply()
        return !exists
    }

    fun anniversary(channelId: String): Anniversary = Anniversary(
        channelId,
        prefs.getString("anniv_debut_$channelId", "") ?: "",
        prefs.getString("anniv_birthday_$channelId", "") ?: ""
    )
    fun saveAnniversary(a: Anniversary) {
        prefs.edit().putString("anniv_debut_${a.channelId}", a.debutDate.trim())
            .putString("anniv_birthday_${a.channelId}", a.birthday.trim()).apply()
    }

    fun memos(channelId: String): List<Memo> {
        val raw = prefs.getString("memos_$channelId", "") ?: ""
        if (raw.isBlank()) return emptyList()
        return raw.split("\n").mapNotNull { line ->
            val parts = line.split("\t", limit = 2)
            if (parts.size == 2) Memo(channelId, parts[0], parts[1]) else null
        }
    }
    fun addMemo(memo: Memo) {
        val list = memos(memo.channelId) + memo
        prefs.edit().putString("memos_${memo.channelId}", list.joinToString("\n") { "${it.date}\t${it.text.replace("\n", " ")}" }).apply()
    }
}
