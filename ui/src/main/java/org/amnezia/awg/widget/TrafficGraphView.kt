/*
 * Copyright © 2026 AmneziaWG Android contributors.
 * SPDX-License-Identifier: Apache-2.0
 */
package org.amnezia.awg.widget

import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import org.amnezia.awg.R
import kotlin.math.max

/** Compact, space-themed graph of recent incoming/outgoing traffic rates. */
class TrafficGraphView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {
    private val download = ArrayDeque<Float>()
    private val upload = ArrayDeque<Float>()
    private var previousRx: Long? = null
    private var previousTx: Long? = null
    private val density = resources.displayMetrics.density
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x263C78A8
        strokeWidth = density
        style = Paint.Style.STROKE
    }
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0x557DB8F5
        style = Paint.Style.FILL
    }
    private val downloadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFF65E6D1.toInt()
        strokeWidth = 2.2f * density
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val uploadPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = 0xFFFF668A.toInt()
        strokeWidth = 2f * density
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }
    private val downloadGlow = Paint(downloadPaint).apply { strokeWidth = 6f * density; alpha = 34 }
    private val uploadGlow = Paint(uploadPaint).apply { strokeWidth = 5f * density; alpha = 28 }
    private val areaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val maxSamples = 36
    private val stars = floatArrayOf(
        .04f,.22f, .12f,.72f, .19f,.13f, .27f,.48f, .36f,.84f, .43f,.25f,
        .51f,.66f, .60f,.12f, .68f,.43f, .76f,.78f, .84f,.24f, .93f,.57f
    )

    fun clearTraffic() {
        download.clear()
        upload.clear()
        previousRx = null
        previousTx = null
        invalidate()
    }

    fun addTotals(rxBytes: Long, txBytes: Long) {
        val oldRx = previousRx
        val oldTx = previousTx
        previousRx = rxBytes
        previousTx = txBytes
        if (oldRx == null || oldTx == null) {
            addSample(0f, 0f)
            return
        }
        // Counters reset when a tunnel restarts; represent that interval as zero traffic.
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
        val left = paddingLeft.toFloat() + 2f * density
        val top = paddingTop.toFloat() + 3f * density
        val right = width - paddingRight.toFloat() - 2f * density
        val bottom = height - paddingBottom.toFloat() - 4f * density
        val plotHeight = bottom - top
        val plotWidth = right - left
        if (plotWidth <= 0f || plotHeight <= 0f) return

        // Quiet starfield: a subtle space motif that never competes with the data.
        for (i in stars.indices step 2) {
            val x = left + stars[i] * plotWidth
            val y = top + stars[i + 1] * plotHeight
            canvas.drawCircle(x, y, if (i % 4 == 0) 1.15f * density else .65f * density, starPaint)
        }
        for (i in 0..3) {
            val y = top + plotHeight * i / 3f
            canvas.drawLine(left, y, right, y, gridPaint)
        }
        drawSeries(canvas, download, left, top, plotWidth, plotHeight, downloadPaint, downloadGlow, 0xFF65E6D1.toInt())
        drawSeries(canvas, upload, left, top, plotWidth, plotHeight, uploadPaint, uploadGlow, 0xFFFF668A.toInt())
    }

    private fun drawSeries(
        canvas: Canvas,
        samples: ArrayDeque<Float>,
        left: Float,
        top: Float,
        plotWidth: Float,
        plotHeight: Float,
        linePaint: Paint,
        glowPaint: Paint,
        fillColor: Int
    ) {
        if (samples.size < 2) return
        val peak = max(1f, samples.maxOrNull() ?: 0f)
        val points = samples.mapIndexed { index, value ->
            val x = left + plotWidth * index / max(1, samples.size - 1).toFloat()
            val y = top + plotHeight - (value / peak) * plotHeight * .88f - plotHeight * .04f
            Pair(x, y)
        }
        val line = Path()
        points.forEachIndexed { index, p ->
            if (index == 0) line.moveTo(p.first, p.second) else {
                val previous = points[index - 1]
                val midX = (previous.first + p.first) / 2f
                line.cubicTo(midX, previous.second, midX, p.second, p.first, p.second)
            }
        }
        val area = Path(line)
        area.lineTo(points.last().first, top + plotHeight)
        area.lineTo(points.first().first, top + plotHeight)
        area.close()
        areaPaint.shader = LinearGradient(
            0f, top, 0f, top + plotHeight,
            (fillColor and 0x00FFFFFF) or 0x3A000000,
            (fillColor and 0x00FFFFFF) or 0x02000000,
            Shader.TileMode.CLAMP
        )
        canvas.drawPath(area, areaPaint)
        canvas.drawPath(line, glowPaint)
        canvas.drawPath(line, linePaint)
        areaPaint.shader = null
    }
}
