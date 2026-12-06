/*
 * Copyright © 2026 AmneziaWG Android contributors.
 * SPDX-License-Identifier: Apache-2.0
 */
package org.amnezia.awg.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import org.amnezia.awg.R
import kotlin.math.max

/** Small, dependency-free graph of recent cumulative tunnel traffic samples. */
class TrafficGraphView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val download = ArrayDeque<Float>()
    private val upload = ArrayDeque<Float>()
    private var previousRx: Long? = null
    private var previousTx: Long? = null
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.md_theme_dark_outline)
        strokeWidth = resources.displayMetrics.density
        style = Paint.Style.STROKE
    }
    private val downloadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.md_theme_dark_primary)
        strokeWidth = 3f * resources.displayMetrics.density
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val uploadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = ContextCompat.getColor(context, R.color.md_theme_dark_secondary)
        strokeWidth = 3f * resources.displayMetrics.density
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val maxSamples = 40

    fun addTotals(rxBytes: Long, txBytes: Long) {
        val oldRx = previousRx
        val oldTx = previousTx
        previousRx = rxBytes
        previousTx = txBytes
        if (oldRx == null || oldTx == null) {
            addSample(0f, 0f)
            return
        }
        // Counters reset when a tunnel restarts; treat a reset as a zero-rate sample.
        val rxRate = if (rxBytes >= oldRx) (rxBytes - oldRx).toFloat() else 0f
        val txRate = if (txBytes >= oldTx) (txBytes - oldTx).toFloat() else 0f
        addSample(rxRate, txRate)
    }

    private fun addSample(rx: Float, tx: Float) {
        download.addLast(rx)
        upload.addLast(tx)
        while (download.size > maxSamples) download.removeFirst()
        while (upload.size > maxSamples) upload.removeFirst()
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val left = paddingLeft.toFloat()
        val top = paddingTop.toFloat()
        val right = width - paddingRight.toFloat()
        val bottom = height - paddingBottom.toFloat()
        val plotHeight = bottom - top
        val plotWidth = right - left
        if (plotWidth <= 0f || plotHeight <= 0f) return
        for (i in 0..3) {
            val y = top + plotHeight * i / 3f
            canvas.drawLine(left, y, right, y, gridPaint)
        }
        drawSeries(canvas, download, left, top, plotWidth, plotHeight, downloadPaint)
        drawSeries(canvas, upload, left, top, plotWidth, plotHeight, uploadPaint)
    }

    private fun drawSeries(
        canvas: Canvas, samples: ArrayDeque<Float>, left: Float, top: Float,
        plotWidth: Float, plotHeight: Float, paint: Paint
    ) {
        if (samples.size < 2) return
        val peak = max(1f, max(samples.maxOrNull() ?: 0f, 1f))
        val path = Path()
        samples.forEachIndexed { index, value ->
            val x = left + plotWidth * index / (maxSamples - 1).toFloat()
            val y = top + plotHeight - (value / peak) * plotHeight
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        canvas.drawPath(path, paint)
    }
}
