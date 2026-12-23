package jp.yoru.oshikatsu

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.*
import java.time.LocalDate
import kotlin.concurrent.thread

class MainActivity : Activity() {
    private lateinit var store: Store
    private lateinit var content: LinearLayout
    private lateinit var banner: TextView
    private var sampleMode = true
    private var channelsCache: List<VtuberChannel> = SampleData.channels()
    private var videosCache: List<LiveVideo> = SampleData.videos()
    private var currentTab = 0
    private var liveOrg = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        store = Store(this)
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        val title = TextView(this).apply { text = "よる推し活"; textSize = 22f; setPadding(24, 24, 24, 8) }
        banner = TextView(this).apply { textSize = 13f; setPadding(24, 4, 24, 8); setTextColor(Color.rgb(160, 60, 0)) }
        val scroll = ScrollView(this)
        content = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(24, 8, 24, 24) }
        scroll.addView(content)
        val tabs = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
        listOf("推し", "ライブ", "検索", "設定").forEachIndexed { idx, label ->
            val b = Button(this).apply { text = label; layoutParams = LinearLayout.LayoutParams(0, -2, 1f) }
            b.setOnClickListener { currentTab = idx; render() }
            tabs.addView(b)
        }
        root.addView(title); root.addView(banner); root.addView(scroll, LinearLayout.LayoutParams(-1, 0, 1f)); root.addView(tabs)
        setContentView(root)
        refreshData()
        render()
    }

    private fun refreshData() {
        val key = store.apiKey()
        if (key.isBlank()) { sampleMode = true; channelsCache = SampleData.channels(); videosCache = SampleData.videos(); updateBanner(); return }
        thread {
            try {
                val client = HolodexClient(key)
                val v = client.live(liveOrg)
                val c = client.channels(50, 0)
                runOnUiThread { sampleMode = false; videosCache = v; if (c.isNotEmpty()) channelsCache = c; updateBanner(); render() }
            } catch (e: Exception) {
                runOnUiThread { sampleMode = true; channelsCache = SampleData.channels(); videosCache = SampleData.videos(); updateBanner(); render() }
            }
        }
    }

    private fun updateBanner() {
        banner.text = if (sampleMode) "サンプルモード: APIキー未設定または通信失敗のため、同梱サンプルデータを表示しています" else ""
        banner.visibility = if (sampleMode) View.VISIBLE else View.GONE
    }

    private fun render() {
        updateBanner()
        content.removeAllViews()
        when (currentTab) { 0 -> renderOshi(); 1 -> renderLive(); 2 -> renderSearch(); else -> renderSettings() }
    }

    private fun header(text: String) { content.addView(TextView(this).apply { this.text = text; textSize = 18f; setPadding(0, 16, 0, 8) }) }
    private fun text(text: String, size: Float = 15f): TextView = TextView(this).apply { this.text = text; textSize = size; setPadding(0, 4, 0, 4) }
    private fun card(): LinearLayout = LinearLayout(this).apply {
        orientation = LinearLayout.VERTICAL; setPadding(16, 12, 16, 12)
        setBackgroundColor(Color.rgb(245, 240, 250))
        layoutParams = LinearLayout.LayoutParams(-1, -2).apply { setMargins(0, 6, 0, 6) }
    }

    private fun renderOshi() {
        header("推し")
        val favs = store.favorites()
        if (favs.isEmpty()) {
            content.addView(text("まだ推しが登録されていません。「検索」タブから ★ で登録してください。"))
            content.addView(text("推し候補（名前で検索して登録）:"))
            SampleData.CANDIDATE_NAMES.forEach { content.addView(text("・$it")) }
            return
        }
        val liveFavs = FilterLogic.sortForOshi(videosCache.filter { v -> favs.any { it.id == v.channelId } })
        val liveIds = liveFavs.filter { it.isLive }.map { it.channelId }.toSet()
        val sorted = favs.sortedByDescending { it.id in liveIds }
        val today = LocalDate.now()
        for (ch in sorted) {
            val c = card()
            c.addView(text((if (ch.id in liveIds) "🔴 ライブ中 " else "") + ch.name, 17f))
            if (ch.org.isNotEmpty()) c.addView(text(ch.org))
            val anniv = store.anniversary(ch.id)
            c.addView(text(AnniversaryLogic.label("デビュー記念日", anniv.debutDate, today)))
            c.addView(text(AnniversaryLogic.label("誕生日", anniv.birthday, today)))
            FilterLogic.videosForChannel(videosCache, ch.id).firstOrNull()?.let { v ->
                c.addView(text((if (v.isLive) "配信中: " else "次回予定: ") + v.title))
            }
            val detail = Button(this).apply { text = "詳細・メモ・記念日編集" }
            detail.setOnClickListener { showDetail(ch) }
            c.addView(detail)
            content.addView(c)
        }
    }

    private fun renderLive() {
        header("ライブ / 予定")
        val spinner = Spinner(this)
        spinner.adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, FilterLogic.ORGS.map { FilterLogic.orgLabel(it) })
        spinner.setSelection(FilterLogic.ORGS.indexOf(liveOrg).coerceAtLeast(0))
        spinner.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(p: AdapterView<*>?, v: View?, pos: Int, id: Long) {
                val newOrg = FilterLogic.ORGS[pos]
                if (newOrg != liveOrg) { liveOrg = newOrg; refreshData() }
            }
            override fun onNothingSelected(p: AdapterView<*>?) {}
        }
        content.addView(spinner)
        val videos = FilterLogic.sortForOshi(FilterLogic.filterVideosByOrg(videosCache, liveOrg))
        if (videos.isEmpty()) content.addView(text("表示できる配信がありません"))
        for (v in videos) {
            val c = card()
            c.addView(text((if (v.isLive) "🔴 " else "🕐 ") + v.title, 16f))
            c.addView(text("${v.channelName}  ${v.startScheduled.ifEmpty { v.startActual }}"))
            if (!v.id.startsWith("sample-")) {
                val open = Button(this).apply { text = "YouTubeで開く" }
                open.setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(v.youtubeUrl()))) }
                c.addView(open)
            }
            content.addView(c)
        }
    }

    private fun renderSearch() {
        header("検索・推し登録")
        val input = EditText(this).apply { hint = "名前で検索（例: 一ノ瀬うるは）" }
        content.addView(input)
        val btn = Button(this).apply { text = "検索" }
        content.addView(btn)
        val resultsHolder = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        content.addView(resultsHolder)
        content.addView(text("推し候補: " + SampleData.CANDIDATE_NAMES.joinToString("、")))
        fun showResults(list: List<VtuberChannel>) {
            resultsHolder.removeAllViews()
            if (list.isEmpty()) resultsHolder.addView(text("見つかりませんでした"))
            for (ch in list) {
                val c = card()
                c.addView(text(ch.name + if (ch.org.isNotEmpty()) "（${ch.org}）" else "", 16f))
                c.addView(text("登録者数 ${ch.subscriberCount} / 動画 ${ch.videoCount} 本"))
                val row = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL }
                val star = Button(this).apply { text = if (store.isFavorite(ch.id)) "★ 登録済み（解除）" else "☆ 推し登録" }
                star.setOnClickListener { store.toggleFavorite(ch); render() }
                val detail = Button(this).apply { text = "詳細" }
                detail.setOnClickListener { showDetail(ch) }
                row.addView(star); row.addView(detail)
                c.addView(row)
                resultsHolder.addView(c)
            }
        }
        btn.setOnClickListener {
            val q = input.text.toString()
            val key = store.apiKey()
            if (key.isBlank() || sampleMode) { showResults(FilterLogic.filterChannelsByQuery(channelsCache, q)) }
            else thread {
                try { val r = HolodexClient(key).searchChannels(q); runOnUiThread { showResults(r) } }
                catch (e: Exception) { runOnUiThread { showResults(FilterLogic.filterChannelsByQuery(channelsCache, q)) } }
            }
        }
        showResults(channelsCache)
    }

    private fun showDetail(ch: VtuberChannel) {
        currentTab = 0
        content.removeAllViews()
        header(ch.name)
        if (ch.org.isNotEmpty()) content.addView(text(ch.org))
        content.addView(text("登録者数 ${ch.subscriberCount} / 動画 ${ch.videoCount} 本 / 総再生 ${ch.viewCount}"))
        if (ch.description.isNotEmpty()) content.addView(text(ch.description))
        val star = Button(this).apply { text = if (store.isFavorite(ch.id)) "★ 登録済み（解除）" else "☆ 推し登録" }
        star.setOnClickListener { store.toggleFavorite(ch); showDetail(ch) }
        content.addView(star)
        // 💡 関連動画導線
        FilterLogic.videosForChannel(videosCache, ch.id).forEach { v ->
            val b = Button(this).apply { text = (if (v.isLive) "🔴 " else "") + v.title }
            if (!v.id.startsWith("sample-")) b.setOnClickListener { startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(v.youtubeUrl()))) }
            content.addView(b)
        }
        // 💡 記念日編集
        header("記念日")
        val anniv = store.anniversary(ch.id)
        val debutInput = EditText(this).apply { hint = "デビュー日 yyyy-MM-dd"; setText(anniv.debutDate) }
        val birthInput = EditText(this).apply { hint = "誕生日 MM-dd または yyyy-MM-dd"; setText(anniv.birthday) }
        content.addView(debutInput); content.addView(birthInput)
        val saveAnniv = Button(this).apply { text = "記念日を保存" }
        saveAnniv.setOnClickListener {
            store.saveAnniversary(Anniversary(ch.id, debutInput.text.toString(), birthInput.text.toString()))
            Toast.makeText(this, "保存しました", Toast.LENGTH_SHORT).show(); showDetail(ch)
        }
        content.addView(saveAnniv)
        // 💡 メモ
        header("推し活メモ")
        store.memos(ch.id).forEach { content.addView(text("${it.date}: ${it.text}")) }
        val memoInput = EditText(this).apply { hint = "一言メモ" }
        content.addView(memoInput)
        val addMemo = Button(this).apply { text = "メモを追加" }
        addMemo.setOnClickListener {
            val t = memoInput.text.toString().trim()
            if (t.isNotEmpty()) { store.addMemo(Memo(ch.id, LocalDate.now().toString(), t)); showDetail(ch) }
        }
        content.addView(addMemo)
        val back = Button(this).apply { text = "戻る" }
        back.setOnClickListener { render() }
        content.addView(back)
    }

    private fun renderSettings() {
        header("設定")
        content.addView(text("Holodex APIキー（端末内のみに保存、外部送信は Holodex API への GET のみ）"))
        val input = EditText(this).apply { hint = "APIキー"; setText(store.apiKey()) }
        content.addView(input)
        val save = Button(this).apply { text = "保存" }
        save.setOnClickListener { store.saveApiKey(input.text.toString()); Toast.makeText(this, "保存しました", Toast.LENGTH_SHORT).show(); refreshData(); render() }
        content.addView(save)
        val del = Button(this).apply { text = "削除" }
        del.setOnClickListener {
            AlertDialog.Builder(this).setMessage("APIキーを削除しますか？").setPositiveButton("削除") { _, _ -> store.clearApiKey(); refreshData(); render() }.setNegativeButton("キャンセル", null).show()
        }
        content.addView(del)
        content.addView(text("APIキーの取得: https://holodex.net にログイン → Settings → API Key で発行してください。詳しくは README.md を参照。"))
        content.addView(text("サンプルモードについて: APIキー未設定、または通信に失敗した場合、同梱サンプルデータで全画面が動作します。画面上部のバナーで明示されます。サンプルは実在チャンネルではありません。"))
    }
}
