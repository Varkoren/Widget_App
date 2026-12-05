package com.example.schedule

import android.app.Activity
import android.os.Bundle
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val v = packageManager.getPackageInfo(packageName, 0).versionName
        setContentView(TextView(this).apply {
            text = "Моё расписание · версия $v\n\nВиджеты: зажмите пустое место на рабочем столе → «Виджеты» → " +
                "«Расписание: сейчас», «Расписание: день», «Расписание: неделя»."
            textSize = 18f
            setPadding(48, 120, 48, 48)
        })
    }
}
