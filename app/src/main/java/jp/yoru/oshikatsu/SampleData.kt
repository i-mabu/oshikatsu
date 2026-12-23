package jp.yoru.oshikatsu

/** ⚙️ APIキー未設定・通信失敗時に使う同梱サンプル。実在チャンネルIDは含めない（IDは sample- 接頭辞）。 */
object SampleData {
val CANDIDATE_NAMES = listOf("一ノ瀬うるは", "ローレン・イロアス", "珠乃井ナナ", "chibidoki", "ズズちゃんねる")

val CHANNELS_JSON = """
[
{"id":"sample-uruha","name":"サンプル推しA","english_name":"Sample A","org":"VSPO","subscriber_count":123000,"video_count":450,"view_count":12000000,"description":"サンプルデータです。実在のチャンネルではありません。"},
{"id":"sample-lauren","name":"サンプル推しB","english_name":"Sample B","org":"Nijisanji","subscriber_count":456000,"video_count":800,"view_count":34000000,"description":"サンプルデータです。"},
{"id":"sample-nana","name":"サンプル推しC","english_name":"Sample C","org":"Nijisanji","subscriber_count":234000,"video_count":600,"view_count":20000000,"description":"サンプルデータです。"}
]
""".trimIndent()

val VIDEOS_JSON = """
[
{"id":"sample-video-1","title":"ライブ中の配信","status":"live","type":"stream","start_actual":"2026-12-05T10:00:00Z","live_viewers":1234,"channel":{"id":"sample-uruha","name":"サンプル推しA","org":"VSPO"}},
{"id":"sample-video-2","title":"今夜の予定配信","status":"upcoming","type":"stream","start_scheduled":"2026-12-05T12:00:00Z","channel":{"id":"sample-lauren","name":"サンプル推しB","org":"Nijisanji"}},
{"id":"sample-video-3","title":"明日の予定配信","status":"upcoming","type":"stream","start_scheduled":"2026-12-06T11:00:00Z","channel":{"id":"sample-nana","name":"サンプル推しC","org":"Nijisanji"}}
]
""".trimIndent()

fun channels(): List<VtuberChannel> = HolodexParser.parseChannels(CHANNELS_JSON)
fun videos(): List<LiveVideo> = HolodexParser.parseVideos(VIDEOS_JSON)
}
