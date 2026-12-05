package com.example.schedule

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.util.SizeF
import android.view.View
import android.widget.RemoteViews
import java.util.Calendar

class L(val name: String, val room: String)

private const val T = "Tarzian Family"
private const val B = "Barsamian Family"
private const val H = "Hall"
private val START = intArrayOf(540, 640, 750, 850)   // 09:00 10:40 12:30 14:10
private val END = intArrayOf(630, 730, 840, 895)     // 10:30 12:10 14:00 14:55

// 1=Пн ... 5=Пт ; 4 слота в день (null = нет урока)
private val WEEK: Map<Int, List<L?>> = mapOf(
    1 to listOf(L("Python", T), L("Операционные системы", H), L("Математика", B), L("Биология", H)),
    2 to listOf(L("Спорт", "Outside"), L("Английский", B), L("Армянский язык", "Kyurtyan"), L("География", "Cafeteria")),
    3 to listOf(L("Intro to CS", B), L("Python", T), L("Социальные науки", "Cafeteria"), null),
    4 to listOf(L("Веб-разработка", T), L("Intro to CS", T), L("Математика", B), null),
    5 to listOf(L("Физика", T), L("Английский", H), L("Веб-разработка", "Cafeteria"), L("Химия", H)),
)
private val DAYS = arrayOf("Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб")

private fun t(m: Int) = "%02d:%02d".format(m / 60, m % 60)
private fun wdOf(c: Calendar) = when (val d = c.get(Calendar.DAY_OF_WEEK)) { in Calendar.MONDAY..Calendar.FRIDAY -> d - 1; else -> 0 }

private class St(val label: String, val name: String, val room: String, val time: String,
                 val note: String, val cur: Int, val today: List<L?>)

private fun compute(): St {
    val c = Calendar.getInstance()
    val m = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
    val wd = wdOf(c)
    val today = WEEK[wd] ?: emptyList()
    val cur = (0..3).firstOrNull { today.getOrNull(it) != null && m >= START[it] && m < END[it] } ?: -1
    val nxt = (0..3).firstOrNull { today.getOrNull(it) != null && START[it] > m }
    if (cur >= 0) {
        val l = today[cur]!!
        val note = nxt?.let { "Дальше: ${today[it]!!.name} · ${today[it]!!.room} в ${t(START[it])}" } ?: "Это последний урок на сегодня"
        return St("СЕЙЧАС", l.name, l.room, "до ${t(END[cur])}", note, cur, today)
    }
    if (nxt != null) {
        val l = today[nxt]!!
        return St("ПЕРЕМЕНА · ДАЛЬШЕ", l.name, l.room, "в ${t(START[nxt])}", "Сейчас урока нет", -1, today)
    }
    for (k in 1..7) {
        val d = (c.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, k) }
        val day = WEEK[wdOf(d)] ?: continue
        val i = day.indexOfFirst { it != null }
        val l = day[i]!!
        val status = if (wd == 0) "Выходной 🎉" else "Уроки на сегодня закончились"
        return St("ДАЛЬШЕ", l.name, l.room, "${DAYS[d.get(Calendar.DAY_OF_WEEK) - 1]} в ${t(START[i])}", status, -1, today)
    }
    return St("", "—", "", "", "", -1, today)
}

class ScheduleWidget : AppWidgetProvider() {

    override fun onUpdate(ctx: Context, mgr: AppWidgetManager, ids: IntArray) = refresh(ctx)

    override fun onReceive(ctx: Context, intent: Intent) {
        super.onReceive(ctx, intent)
        if (intent.action != AppWidgetManager.ACTION_APPWIDGET_UPDATE) refresh(ctx)
    }

    private fun refresh(ctx: Context) {
        val mgr = AppWidgetManager.getInstance(ctx)
        val ids = mgr.getAppWidgetIds(ComponentName(ctx, ScheduleWidget::class.java))
        if (ids.isEmpty()) return
        val st = compute()
        val sizes = mapOf(
            SizeF(110f, 110f) to view(ctx, st, 0),
            SizeF(250f, 110f) to view(ctx, st, 1),
            SizeF(250f, 250f) to view(ctx, st, 2),
        )
        ids.forEach { mgr.updateAppWidget(it, RemoteViews(sizes)) }
        scheduleNext(ctx)
    }

    private fun view(ctx: Context, s: St, level: Int): RemoteViews {
        val rv = RemoteViews(ctx.packageName, R.layout.widget)
        rv.setTextViewText(R.id.tvLabel, s.label)
        rv.setTextViewText(R.id.tvName, s.name)
        rv.setTextViewText(R.id.tvRoom, if (s.room.isEmpty()) "" else "Кабинет: ${s.room}")
        rv.setTextViewText(R.id.tvTime, s.time)
        rv.setTextViewText(R.id.tvNext, s.note)
        rv.setViewVisibility(R.id.tvNext, if (level >= 1) View.VISIBLE else View.GONE)
        rv.setViewVisibility(R.id.list, if (level >= 2) View.VISIBLE else View.GONE)
        if (level >= 2) s.today.forEachIndexed { i, l ->
            if (l == null) return@forEachIndexed
            val r = RemoteViews(ctx.packageName, R.layout.row)
            val col = if (i == s.cur) 0xFF5B8CFF.toInt() else 0xFFB0B0B8.toInt()
            r.setTextViewText(R.id.tvT, t(START[i])); r.setTextViewText(R.id.tvN, l.name); r.setTextViewText(R.id.tvR, l.room)
            listOf(R.id.tvT, R.id.tvN, R.id.tvR).forEach { r.setTextColor(it, col) }
            rv.addView(R.id.list, r)
        }
        rv.setOnClickPendingIntent(R.id.root, pi(ctx))
        return rv
    }

    private fun pi(ctx: Context) = PendingIntent.getBroadcast(
        ctx, 0, Intent(ctx, ScheduleWidget::class.java).setAction("com.example.schedule.REFRESH"),
        PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT)

    // будим виджет ровно в момент начала/конца ближайшего урока
    private fun scheduleNext(ctx: Context) {
        val c = Calendar.getInstance()
        val m = c.get(Calendar.HOUR_OF_DAY) * 60 + c.get(Calendar.MINUTE)
        val nb = (START + END).filter { it > m }.minOrNull()
        val at = (c.clone() as Calendar).apply {
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            if (nb != null) { set(Calendar.HOUR_OF_DAY, nb / 60); set(Calendar.MINUTE, nb % 60) }
            else { add(Calendar.DAY_OF_YEAR, 1); set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 1) }
        }
        (ctx.getSystemService(Context.ALARM_SERVICE) as AlarmManager)
            .setAndAllowWhileIdle(AlarmManager.RTC, at.timeInMillis, pi(ctx))
    }
}
