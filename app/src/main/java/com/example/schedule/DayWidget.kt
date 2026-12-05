package com.example.schedule

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.util.Calendar

private val FULL = arrayOf("", "Понедельник", "Вторник", "Среда", "Четверг", "Пятница")
private const val NAV = "com.example.schedule.DAY_NAV"

class DayWidget : AppWidgetProvider() {

    private fun prefs(c: Context) = c.getSharedPreferences("day", Context.MODE_PRIVATE)
    private fun todayWd() = wdOf(Calendar.getInstance())
    private fun sel(c: Context, id: Int) = prefs(c).getInt("d$id", -1).let { if (it in 1..5) it else todayWd().coerceAtLeast(1) }

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) =
        ids.forEach { mgr.updateAppWidget(it, build(ctx, it)) }

    override fun onDeleted(ctx: Context, ids: IntArray) {
        val e = prefs(ctx).edit(); ids.forEach { e.remove("d$it") }; e.apply()
    }

    override fun onReceive(ctx: Context, i: Intent) {
        super.onReceive(ctx, i)
        if (i.action != NAV) return
        val id = i.getIntExtra("id", 0); val delta = i.getIntExtra("delta", 0)
        if (delta == 0) prefs(ctx).edit().remove("d$id").apply()
        else prefs(ctx).edit().putInt("d$id", (sel(ctx, id) - 1 + delta + 5) % 5 + 1).apply()
        AppWidgetManager.getInstance(ctx).updateAppWidget(id, build(ctx, id))
    }

    private fun nav(ctx: Context, id: Int, delta: Int) = PendingIntent.getBroadcast(
        ctx, id * 3 + delta + 1, Intent(ctx, DayWidget::class.java).setAction(NAV).putExtra("id", id).putExtra("delta", delta),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    private fun build(ctx: Context, id: Int): RemoteViews {
        val d = sel(ctx, id)
        val c = Calendar.getInstance()
        val m = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
        val isToday = d == todayWd()
        val lessons = WEEK[d] ?: emptyList()
        val rv = RemoteViews(ctx.packageName, R.layout.day)
        rv.setTextViewText(R.id.tvTitle, FULL[d])
        rv.setTextViewText(R.id.tvSub, "Уроков: ${lessons.count { it != null }}" + if (isToday) " · сегодня" else " · нажмите на день, чтобы вернуться к сегодня")
        lessons.forEachIndexed { i, l ->
            if (l == null) return@forEachIndexed
            val col = when {
                isToday && m >= START[i] && m < END[i] -> 0xFF5B8CFF.toInt()
                isToday && m >= END[i] -> 0xFF6A6A72.toInt()
                else -> 0xFFE8E8EE.toInt()
            }
            val r = RemoteViews(ctx.packageName, R.layout.row)
            r.setTextViewText(R.id.tvT, t(START[i])); r.setTextViewText(R.id.tvN, l.name); r.setTextViewText(R.id.tvR, l.room)
            listOf(R.id.tvT, R.id.tvN, R.id.tvR).forEach { r.setTextColor(it, col) }
            rv.addView(R.id.list, r)
        }
        rv.setOnClickPendingIntent(R.id.tvPrev, nav(ctx, id, -1))
        rv.setOnClickPendingIntent(R.id.tvNext, nav(ctx, id, 1))
        rv.setOnClickPendingIntent(R.id.tvTitle, nav(ctx, id, 0))
        return rv
    }
}
