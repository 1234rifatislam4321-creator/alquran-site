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
        val hijriText = "${hijri.dayOfMonth} ${hijri.month} ${hijri.get(ChronoField.YEAR_OF_ERA)} হিজরি"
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
