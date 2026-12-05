package com.example.livetranslate.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.livetranslate.MainActivity
import com.example.livetranslate.R

/**
 * Виджет на главный экран: быстрый запуск всех режимов перевода.
 * Тап по кнопке открывает приложение сразу в нужном разделе.
 * Добавление: долгий тап по главному экрану → «Виджеты» → Live Translate.
 */
class TranslateWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        ids.forEach { id -> manager.updateAppWidget(id, buildViews(context)) }
    }

    private fun buildViews(context: Context): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_translate)
        views.setOnClickPendingIntent(R.id.widget_camera, openApp(context, "camera", 0))
        views.setOnClickPendingIntent(R.id.widget_screen, openApp(context, "screen", 1))
        views.setOnClickPendingIntent(R.id.widget_photo, openApp(context, "photo", 2))
        views.setOnClickPendingIntent(R.id.widget_text, openApp(context, "text", 3))
        return views
    }

    private fun openApp(context: Context, tab: String, requestCode: Int): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            putExtra(MainActivity.EXTRA_TAB, tab)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context, requestCode, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
