package jp.yoru.oshikatsu

import java.time.LocalDate
import java.time.temporal.ChronoUnit

object AnniversaryLogic {
    /** ⚙️ 次回記念日までの日数。date は yyyy-MM-dd または MM-dd。未設定・不正なら null。当日は 0。 */
    fun daysUntilNext(date: String, today: LocalDate): Long? {
        if (date.isBlank()) return null
        return try {
            val parts = date.split("-").map { it.toInt() }
            val month: Int; val day: Int
            when (parts.size) {
                3 -> { month = parts[1]; day = parts[2] }
                2 -> { month = parts[0]; day = parts[1] }
                else -> return null
            }
            var next = LocalDate.of(today.year, month, day)
            if (next.isBefore(today)) next = next.plusYears(1)
            ChronoUnit.DAYS.between(today, next)
        } catch (e: Exception) { null }
    }

    fun label(kind: String, date: String, today: LocalDate): String {
        val days = daysUntilNext(date, today) ?: return "$kind: 未設定"
        return when (days) {
            0L -> "$kind: 今日！"
            else -> "$kind: あと${days}日（${date}）"
        }
    }
}
