package jp.yoru.oshikatsu

object FilterLogic {
    val ORGS = listOf("", "Hololive", "Nijisanji", "VSPO", "Independents", "VShojo", "774inc")
    fun orgLabel(org: String): String = when (org) {
        "" -> "すべて"; "VSPO" -> "VSPO!"; else -> org
    }
    /** 🌐 Holodex API の org パラメータ値。VSPO は API 上 "VSpo" 表記の揺れがあるため表示名と分ける。 */
    fun orgApiValue(org: String): String = org

    fun filterVideosByOrg(videos: List<LiveVideo>, org: String): List<LiveVideo> =
        if (org.isEmpty()) videos else videos.filter { it.org.equals(org, ignoreCase = true) }

    fun filterChannelsByQuery(channels: List<VtuberChannel>, query: String): List<VtuberChannel> {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return channels
        return channels.filter {
            it.name.lowercase().contains(q) || it.englishName.lowercase().contains(q) || it.org.lowercase().contains(q)
        }
    }

    /** 🚀 推しタブ用: ライブ中を先頭、次に開始予定（時刻順）、それ以外。 */
    fun sortForOshi(videos: List<LiveVideo>): List<LiveVideo> =
        videos.sortedWith(compareBy(
            { if (it.isLive) 0 else if (it.status == "upcoming") 1 else 2 },
            { it.startScheduled.ifEmpty { it.startActual } }
        ))

    fun videosForChannel(videos: List<LiveVideo>, channelId: String): List<LiveVideo> =
        sortForOshi(videos.filter { it.channelId == channelId })
}
