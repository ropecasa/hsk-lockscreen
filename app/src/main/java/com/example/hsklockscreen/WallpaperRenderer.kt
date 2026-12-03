package com.example.hsklockscreen

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.display.DisplayManager
import android.os.Build
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.DisplayMetrics
import android.view.Display
import android.view.WindowManager

object WallpaperRenderer {
    private const val BG_COLOR = "#0D0F14"
    private const val COLOR_BADGE = "#E53935"
    private const val COLOR_HANZI = "#FFFFFF"
    private const val COLOR_PINYIN = "#FFB74D"
    private const val COLOR_MEANING = "#CFD8DC"
    private const val COLOR_EXAMPLE = "#90A4AE"
    private const val LINE_SPACING_MULT = 1.15f

    fun render(context: Context, word: HskWord): Bitmap {
        val (width, height) = getScreenResolution(context)
        return render(word, width, height)
    }

    fun render(word: HskWord, width: Int, height: Int): Bitmap {
        val safeWidth = width.coerceAtLeast(1)
        val safeHeight = height.coerceAtLeast(1)
        val bitmap = Bitmap.createBitmap(safeWidth, safeHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        canvas.drawColor(Color.parseColor(BG_COLOR))

        val centerX = safeWidth / 2f
        val maxTextWidth = (safeWidth * 0.8f).toInt().coerceAtLeast(1)
        val horizontalPadding = (safeWidth - maxTextWidth) / 2f

        // HSK Badge
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(COLOR_BADGE)
            textSize = safeWidth * 0.042f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("HSK ${word.level}", centerX, safeHeight * 0.42f, badgePaint)

        // Hanzi (scaled down if long idioms/conjunctions exceed maxTextWidth)
        val hanziPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(COLOR_HANZI)
            textSize = safeWidth * 0.18f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        fitTextSize(hanziPaint, word.hanzi, maxTextWidth.toFloat())
        canvas.drawText(word.hanzi, centerX, safeHeight * 0.52f, hanziPaint)

        // Pinyin (scaled down if multi-word pinyin exceeds maxTextWidth)
        val pinyinPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(COLOR_PINYIN)
            textSize = safeWidth * 0.065f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textAlign = Paint.Align.CENTER
        }
        fitTextSize(pinyinPaint, word.pinyin, maxTextWidth.toFloat())
        canvas.drawText(word.pinyin, centerX, safeHeight * 0.58f, pinyinPaint)

        // Meaning block
        val meaningText = formatMeaning(word.pos, word.meaning)
        val meaningPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor(COLOR_MEANING)
            textSize = safeWidth * 0.048f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        }
        val meaningLayout = buildCenteredLayout(meaningText, meaningPaint, maxTextWidth)
        val meaningTopY = safeHeight * 0.62f
        drawLayout(canvas, meaningLayout, horizontalPadding, meaningTopY)

        // Optional example sentence block
        val exampleText = formatExample(word.example)
        if (exampleText != null) {
            val examplePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.parseColor(COLOR_EXAMPLE)
                textSize = safeWidth * 0.045f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val exampleLayout = buildCenteredLayout(exampleText, examplePaint, maxTextWidth)
            val minExampleTopY = meaningTopY + meaningLayout.height + safeHeight * 0.025f
            val exampleTopY = maxOf(safeHeight * 0.72f, minExampleTopY)
            drawLayout(canvas, exampleLayout, horizontalPadding, exampleTopY)
        }

        return bitmap
    }

    internal fun formatMeaning(pos: String, meaning: String): String {
        val cleanPos = pos.trim()
        val cleanMeaning = meaning.trim()
        return if (cleanPos.isNotEmpty()) "($cleanPos) $cleanMeaning" else cleanMeaning
    }

    internal fun formatExample(example: String): String? {
        val cleanExample = example.trim()
        return if (cleanExample.isNotEmpty()) "「$cleanExample」" else null
    }

    private fun fitTextSize(paint: Paint, text: String, maxWidth: Float) {
        if (text.isEmpty() || maxWidth <= 0f) return
        val measured = paint.measureText(text)
        if (measured > maxWidth) {
            paint.textSize = paint.textSize * (maxWidth / measured)
        }
    }

    private fun buildCenteredLayout(text: String, paint: TextPaint, width: Int): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, LINE_SPACING_MULT)
            .setIncludePad(false)
            .build()
    }

    private fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
    }

    private fun getScreenResolution(context: Context): Pair<Int, Int> {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            val windowManager = context.getSystemService(WindowManager::class.java)
            if (windowManager != null) {
                val bounds = windowManager.maximumWindowMetrics.bounds
                if (bounds.width() > 0 && bounds.height() > 0) {
                    return bounds.width() to bounds.height()
                }
            }
        } else {
            val displayManager =
                context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager
            val display = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)
            if (display != null) {
                val metrics = DisplayMetrics()
                @Suppress("DEPRECATION")
                display.getRealMetrics(metrics)
                if (metrics.widthPixels > 0 && metrics.heightPixels > 0) {
                    return metrics.widthPixels to metrics.heightPixels
                }
            }
        }

        val fallback = context.resources.displayMetrics
        return fallback.widthPixels.coerceAtLeast(1080) to
            fallback.heightPixels.coerceAtLeast(1920)
    }
}
