package com.example.schedule

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews

class WeekWidget : AppWidgetProvider() {
    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) {
        val all = WEEK.values.flatten().filterNotNull()
        val counts = all.groupingBy { it.name }.eachCount().entries
            .sortedWith(compareByDescending<Map.Entry<String, Int>> { it.value }.thenBy { it.key })
        val rv = RemoteViews(ctx.packageName, R.layout.week)
        rv.removeAllViews(R.id.list)
        rv.setTextViewText(R.id.tvSub, "${all.size} уроков · ${counts.size} предметов")
        counts.forEach { (name, n) ->
            val r = RemoteViews(ctx.packageName, R.layout.week_row)
            r.setTextViewText(R.id.tvC, "×$n"); r.setTextViewText(R.id.tvN, name); r.setTextViewText(R.id.tvT, TEACH[name] ?: "")
            rv.addView(R.id.list, r)
        }
        ids.forEach { mgr.updateAppWidget(it, rv) }
    }
}
