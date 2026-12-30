package com.rifat.alquranwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.time.chrono.HijrahDate
import java.time.LocalDate
import java.time.temporal.ChronoField
import java.time.format.DateTimeFormatter
import java.util.Locale

class PrayerWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val today = LocalDate.now()
        val hijri = HijrahDate.now()
        val hijriMonths = listOf("মুহাররম", "সফর", "রবিউল আউয়াল", "রবিউস সানি", "জমাদিউল আউয়াল", "জমাদিউস সানি", "রজব", "শাবান", "রমজান", "শাওয়াল", "জিলকদ", "জিলহজ")
        val hijriDay = hijri.get(ChronoField.DAY_OF_MONTH)
        val hijriMonth = hijriMonths[hijri.get(ChronoField.MONTH_OF_YEAR) - 1]
        val hijriText = "$hijriDay $hijriMonth ${hijri.get(ChronoField.YEAR_OF_ERA)} হিজরি"
        val dateText = today.format(DateTimeFormatter.ofPattern("dd MMMM yyyy", Locale("bn", "BD")))
        ids.forEach { id ->
            val views = RemoteViews(context.packageName, R.layout.prayer_widget)
            views.setTextViewText(R.id.hijri, hijriText)
            views.setTextViewText(R.id.gregorian, dateText)
            views.setTextViewText(R.id.prayer, "নামাজের সময়")
            views.setTextViewText(R.id.countdown, "GPS সেটআপ বাকি")
            manager.updateAppWidget(id, views)
        }
    }
}
