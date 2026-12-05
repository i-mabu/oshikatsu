package jp.yoru.oshikatsu

data class VtuberChannel(
    val id: String,
    val name: String,
    val englishName: String = "",
    val org: String = "",
    val suborg: String = "",
    val photo: String = "",
    val subscriberCount: Long = 0L,
    val videoCount: Long = 0L,
    val viewCount: Long = 0L,
    val description: String = ""
)

data class LiveVideo(
    val id: String,
    val title: String,
    val channelId: String,
    val channelName: String,
    val org: String = "",
    val status: String = "", // live / upcoming / past
    val startScheduled: String = "", // ISO8601
    val startActual: String = "",
    val liveViewers: Long = 0L,
    val type: String = "stream"
) {
    val isLive: Boolean get() = status == "live"
    fun youtubeUrl(): String = "https://www.youtube.com/watch?v=" + id
}

data class Anniversary(
    val channelId: String,
    val debutDate: String = "", // yyyy-MM-dd or ""
    val birthday: String = ""   // MM-dd or yyyy-MM-dd or ""
)

data class Memo(
    val channelId: String,
    val date: String, // yyyy-MM-dd
    val text: String
)
