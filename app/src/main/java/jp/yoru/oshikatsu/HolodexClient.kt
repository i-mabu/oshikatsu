package jp.yoru.oshikatsu

import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/** ⚠️ Holodex API v2 への GET のみ。失敗時は例外を投げ、呼び出し側がサンプルモードへ落とす。 */
class HolodexClient(private val apiKey: String) {
    private fun get(path: String): String {
        val conn = URL("https://holodex.net/api/v2$path").openConnection() as HttpURLConnection
        conn.requestMethod = "GET"
        conn.connectTimeout = 10000
        conn.readTimeout = 10000
        conn.setRequestProperty("X-APIKEY", apiKey)
        conn.setRequestProperty("Accept", "application/json")
        try {
            val code = conn.responseCode
            if (code !in 200..299) throw IllegalStateException("Holodex HTTP $code")
            return conn.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }
        } finally { conn.disconnect() }
    }

    fun live(org: String): List<LiveVideo> {
        val q = if (org.isEmpty()) "" else "?org=" + URLEncoder.encode(org, "UTF-8") + "&limit=50"
        val suffix = if (q.isEmpty()) "?limit=50" else q
        return HolodexParser.parseVideos(get("/live$suffix"))
    }

    fun channels(limit: Int = 50, offset: Int = 0): List<VtuberChannel> =
        HolodexParser.parseChannels(get("/channels?type=vtuber&limit=$limit&offset=$offset&sort=subscriber_count&order=desc"))

    fun searchChannels(query: String): List<VtuberChannel> {
        // 🧭 Holodex に名前検索専用エンドポイントは無いため、一覧を取得して端末側で絞る
        return FilterLogic.filterChannelsByQuery(channels(100, 0), query)
    }

    fun channelVideos(channelId: String): List<LiveVideo> =
        HolodexParser.parseVideos(get("/live?channels=" + URLEncoder.encode(channelId, "UTF-8")))
}
