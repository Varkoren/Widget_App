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

class L(val name: String, val room: String) { val teacher get() = TEACH[name] ?: "" }

val TEACH = mapOf(
    "Python" to "Albert Zaqaryan", "Операционные системы" to "Arsen Mkhitaryan", "Математика" to "Narine Arakelyan",
    "Биология" to "Armine Mkrtchyan", "Спорт" to "Norayr Madatyan", "Английский" to "Elina Karapetyan",
    "Армянский язык" to "Arthur Manasyan", "География" to "Knarik Yeghiazaryan", "Intro to CS" to "Armen Marjinyan",
    "Социальные науки" to "Vahram Tokmajyan", "Веб-разработка" to "Ararat Barseghyan", "Физика" to "Astghik Ghazaryan",
    "Химия" to "Armine Mkrtchyan",
)

private const val T = "Tarzian Family"
private const val B = "Barsamian Family"
private const val H = "Hall"
val START = intArrayOf(540, 640, 750, 850)   // 09:00 10:40 12:30 14:10
val END = intArrayOf(630, 730, 840, 895)     // 10:30 12:10 14:00 14:55

// 1=Пн ... 5=Пт ; 4 слота в день (null = нет урока)
val WEEK: Map<Int, List<L?>> = mapOf(
    1 to listOf(L("Python", T), L("Операционные системы", H), L("Математика", B), L("Биология", H)),
    2 to listOf(L("Спорт", "Outside"), L("Английский", B), L("Армянский язык", "Kyurtyan"), L("География", "Cafeteria")),
    3 to listOf(L("Intro to CS", B), L("Python", T), L("Социальные науки", "Cafeteria"), null),
    4 to listOf(L("Веб-разработка", T), L("Intro to CS", T), L("Математика", B), null),
    5 to listOf(L("Физика", T), L("Английский", H), L("Веб-разработка", "Cafeteria"), L("Химия", H)),
)
val DAYS = arrayOf("Вс", "Пн", "Вт", "Ср", "Чт", "Пт", "Сб")

fun t(m: Int) = "%02d:%02d".format(m / 60, m % 60)
fun wdOf(c: Calendar) = when (val d = c.get(Calendar.DAY_OF_WEEK)) { in Calendar.MONDAY..Calendar.FRIDAY -> d - 1; else -> 0 }

