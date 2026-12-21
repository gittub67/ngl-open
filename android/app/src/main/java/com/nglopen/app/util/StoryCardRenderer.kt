package com.nglopen.app.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.nglopen.app.model.CardTheme
import java.io.File
import java.io.FileOutputStream

object StoryCardRenderer {
    fun renderAndSharePromptCard(
        context: Context,
        username: String,
        avatarEmoji: String,
        promptText: String,
        linkUrl: String,
        theme: CardTheme
    ) {
        val bitmap = createPromptBitmap(username, avatarEmoji, promptText, linkUrl, theme)
        val uri = saveToCache(context, bitmap, "prompt_card.png")
        launchShareSheet(context, uri, "Send me anonymous messages! $linkUrl")
    }

    fun renderAndShareReplyCard(
        context: Context,
        promptText: String,
        questionText: String,
        replyText: String,
        theme: CardTheme
    ) {
        val bitmap = createReplyBitmap(promptText, questionText, replyText, theme)
        val uri = saveToCache(context, bitmap, "reply_card.png")
        launchShareSheet(context, uri, replyText.ifBlank { questionText })
    }

    private fun createPromptBitmap(
        username: String,
        avatarEmoji: String,
        promptText: String,
        linkUrl: String,
        theme: CardTheme
    ): Bitmap {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(theme.startColor.toInt(), theme.midColor.toInt(), theme.endColor.toInt()),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val cardRect = RectF(90f, 540f, w - 90f, 1260f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(cardRect, 56f, 56f, cardPaint)

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 42f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("$avatarEmoji @$username", w / 2f, 650f, headerPaint)

        val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 62f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val layout = StaticLayout.Builder.obtain(promptText, 0, promptText.length, bodyPaint, w - 280)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(12f, 1f)
            .build()
        canvas.save()
        canvas.translate(140f, 770f)
        layout.draw(canvas)
        canvas.restore()

        val pillRect = RectF(160f, 1340f, w - 160f, 1460f)
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(235, 255, 255, 255)
        }
        canvas.drawRoundRect(pillRect, 60f, 60f, pillPaint)

        val linkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 34f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("🔗 $linkUrl", w / 2f, 1412f, linkPaint)

        return bmp
    }

    private fun createReplyBitmap(
        promptText: String,
        questionText: String,
        replyText: String,
        theme: CardTheme
    ): Bitmap {
        val w = 1080
        val h = 1920
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(theme.startColor.toInt(), theme.midColor.toInt(), theme.endColor.toInt()),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val cardRect = RectF(90f, 440f, w - 90f, 1080f)
        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        canvas.drawRoundRect(cardRect, 56f, 56f, cardPaint)

        val topBand = RectF(90f, 440f, w - 90f, 600f)
        val topPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                90f, 440f, w - 90f, 600f,
                theme.startColor.toInt(), theme.endColor.toInt(),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(topBand, 56f, 56f, topPaint)

        val promptPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 40f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(promptText.take(40), w / 2f, 535f, promptPaint)

        val qPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#111827")
            textSize = 54f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val qLayout = StaticLayout.Builder.obtain(questionText, 0, questionText.length, qPaint, w - 280)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(10f, 1f)
            .build()
        canvas.save()
        canvas.translate(140f, 680f)
        qLayout.draw(canvas)
        canvas.restore()

        if (replyText.isNotBlank()) {
            val rPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 56f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val rLayout = StaticLayout.Builder.obtain(replyText, 0, replyText.length, rPaint, w - 220)
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setLineSpacing(12f, 1f)
                .build()
            canvas.save()
            canvas.translate(110f, 1180f)
            rLayout.draw(canvas)
            canvas.restore()
        }

        return bmp
    }

    private fun saveToCache(context: Context, bitmap: Bitmap, filename: String): Uri {
        val dir = File(context.cacheDir, "cards").apply { mkdirs() }
        val file = File(dir, filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    }

    private fun launchShareSheet(context: Context, imageUri: Uri, caption: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, imageUri)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Story Card"))
    }
}
