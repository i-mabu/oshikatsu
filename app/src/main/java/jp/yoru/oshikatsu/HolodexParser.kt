package jp.yoru.oshikatsu

object HolodexParser {
    private fun Map<*, *>.str(key: String): String = (this[key] as? String) ?: ""
    private fun Map<*, *>.num(key: String): Long = when (val v = this[key]) {
        is Double -> v.toLong()
        is String -> v.toLongOrNull() ?: 0L
        else -> 0L
    }

    fun parseChannels(json: String): List<VtuberChannel> {
        val root = MiniJson.parse(json)
        val items: List<*> = when (root) {
            is List<*> -> root
            is Map<*, *> -> (root["items"] as? List<*>) ?: emptyList<Any>()
            else -> emptyList<Any>()
        }
        return items.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val id = m.str("id"); if (id.isEmpty()) return@mapNotNull null
            VtuberChannel(
                id = id, name = m.str("name").ifEmpty { m.str("english_name") },
                englishName = m.str("english_name"), org = m.str("org"), suborg = m.str("suborg"),
                photo = m.str("photo"), subscriberCount = m.num("subscriber_count"),
                videoCount = m.num("video_count"), viewCount = m.num("view_count"),
                description = m.str("description")
            )
        }
    }

    fun parseVideos(json: String): List<LiveVideo> {
        val root = MiniJson.parse(json)
        val items: List<*> = when (root) {
            is List<*> -> root
            is Map<*, *> -> (root["items"] as? List<*>) ?: emptyList<Any>()
            else -> emptyList<Any>()
        }
        return items.mapNotNull { item ->
            val m = item as? Map<*, *> ?: return@mapNotNull null
            val id = m.str("id"); if (id.isEmpty()) return@mapNotNull null
            val ch = m["channel"] as? Map<*, *>
            LiveVideo(
                id = id, title = m.str("title"),
                channelId = ch?.str("id") ?: "", channelName = ch?.str("name") ?: "",
                org = ch?.str("org") ?: "", status = m.str("status"),
                startScheduled = m.str("start_scheduled"), startActual = m.str("start_actual"),
                liveViewers = m.num("live_viewers"), type = m.str("type").ifEmpty { "stream" }
            )
        }
    }
}
