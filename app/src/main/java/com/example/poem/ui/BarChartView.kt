package com.example.poem.ui

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.poem.R

class BarChartView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var values = FloatArray(7)
    private var labels = arrayOf("", "", "", "", "", "", "")
    private var unit = ""

    private val barPaint = Paint()
    private val linePaint = Paint()
    private val textPaint = Paint()

    init {
        barPaint.isAntiAlias = true
        barPaint.color = ContextCompat.getColor(context, R.color.accent_blue)

        linePaint.isAntiAlias = true
        linePaint.color = ContextCompat.getColor(context, R.color.divider)
        linePaint.strokeWidth = dp(1f)

        textPaint.isAntiAlias = true
        textPaint.color = ContextCompat.getColor(context, R.color.text_secondary)
        textPaint.textSize = sp(10f)
    }

    fun setData(newValues: FloatArray, newLabels: Array<String>, newUnit: String) {
        values = newValues
        labels = newLabels
        unit = newUnit
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val left = dp(48f)
        val right = width - dp(12f)
        val top = dp(24f)
        val bottom = height - dp(30f)

        val chartWidth = right - left
        val chartHeight = bottom - top

        if (chartWidth <= 0 || chartHeight <= 0) return

        // 找最大值
        var max = 0f
        for (i in 0..6) {
            if (values[i] > max) {
                max = values[i]
            }
        }

        if (max <= 0f) {
            max = 1f
        }

        if (unit == "小时") {
            // 至少 0.1 小时，避免刻度全是 0
            if (max < 0.1f) {
                max = 0.1f
            }
        } else {
            // 篇数取 4 的倍数，纵轴是整数
            max = ((max / 4f).toInt() + 1) * 4f
        }

        // 5 条横线 + 纵轴刻度
        for (i in 0..4) {
            val y = bottom - chartHeight * i / 4f
            canvas.drawLine(left, y, right, y, linePaint)

            val value = max * i / 4f
            val text: String

            if (unit == "小时") {
                text = String.format("%.2f", value)
            } else {
                text = value.toInt().toString()
            }

            textPaint.textAlign = Paint.Align.RIGHT
            canvas.drawText(text, left - dp(6f), y + dp(4f), textPaint)
        }

        // 纵轴和横轴
        canvas.drawLine(left, top, left, bottom, linePaint)
        canvas.drawLine(left, bottom, right, bottom, linePaint)

        // 柱子
        val slot = chartWidth / 7f
        val barWidth = slot * 0.5f

        for (i in 0..6) {
            val value = values[i]
            val barHeight = chartHeight * value / max
            val centerX = left + slot * i + slot / 2f

            val rectLeft = centerX - barWidth / 2f
            val rectRight = centerX + barWidth / 2f
            val rectTop = bottom - barHeight

            canvas.drawRect(rectLeft, rectTop, rectRight, bottom, barPaint)

            // 周几
            textPaint.textAlign = Paint.Align.CENTER
            canvas.drawText(labels[i], centerX, bottom + dp(18f), textPaint)

            // 柱子上的数值
            if (value > 0f) {
                val valueText: String

                if (unit == "小时") {
                    if (value < 0.1f) {
                        valueText = "<0.1h"
                    } else {
                        valueText = String.format("%.1fh", value)
                    }
                } else {
                    valueText = value.toInt().toString()
                }

                canvas.drawText(valueText, centerX, rectTop - dp(6f), textPaint)
            }
        }
    }

    private fun dp(value: Float): Float {
        return value * resources.displayMetrics.density
    }

    private fun sp(value: Float): Float {
        return value * resources.displayMetrics.scaledDensity
    }
}