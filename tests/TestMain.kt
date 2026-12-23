import jp.yoru.oshikatsu.*
import java.time.LocalDate

object TestMain {
    private var passed = 0
    private fun verify(cond: Boolean, name: String) {
        if (!cond) throw AssertionError("FAILED: $name")
        passed++; println("ok: $name")
    }
    @JvmStatic fun main(args: Array<String>) {
        // 💡 記念日カウントダウン
        val today = LocalDate.of(2026, 12, 5)
        verify(AnniversaryLogic.daysUntilNext("2020-12-05", today) == 0L, "debut today is 0")
        verify(AnniversaryLogic.daysUntilNext("12-06", today) == 1L, "birthday tomorrow is 1")
        verify(AnniversaryLogic.daysUntilNext("12-04", today) == 364L, "past date rolls to next year")
        verify(AnniversaryLogic.daysUntilNext("", today) == null, "blank is null")
        verify(AnniversaryLogic.daysUntilNext("2020-02-30", today) == null, "invalid date is null")
        verify(AnniversaryLogic.label("誕生日", "", today).contains("未設定"), "label unset")

        // 💡 Holodex JSON パース
        val channels = HolodexParser.parseChannels(SampleData.CHANNELS_JSON)
        verify(channels.size == 3, "sample channels size")
        verify(channels[0].subscriberCount == 123000L, "subscriber count parsed")
        verify(channels[1].org == "Nijisanji", "org parsed")
        val videos = HolodexParser.parseVideos(SampleData.VIDEOS_JSON)
        verify(videos.size == 3, "sample videos size")
        verify(videos[0].isLive, "live flag")
        verify(videos[0].channelName.isNotEmpty(), "nested channel name")
        verify(HolodexParser.parseChannels("{}").isEmpty(), "empty object parses to empty")
        verify(HolodexParser.parseVideos("[]").isEmpty(), "empty array parses to empty")

        // 💡 フィルタ / ソート
        verify(FilterLogic.filterVideosByOrg(videos, "Nijisanji").size == 2, "filter by org")
        verify(FilterLogic.filterVideosByOrg(videos, "").size == 3, "filter all")
        verify(FilterLogic.sortForOshi(videos).first().isLive, "live sorted first")
        verify(FilterLogic.filterChannelsByQuery(channels, "サンプル推しB").size == 1, "search by name")
        verify(FilterLogic.filterChannelsByQuery(channels, "").size == 3, "search empty query")
        verify(FilterLogic.videosForChannel(videos, channels[0].id).size == 1, "videos for channel")
        verify(SampleData.CANDIDATE_NAMES.contains("一ノ瀬うるは"), "candidate names present")
        verify(channels.none { !it.id.startsWith("sample-") }, "sample ids are not real channel ids")

        println("ALL TESTS PASSED: $passed checks")
    }
}
