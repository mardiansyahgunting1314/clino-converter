package com.udin.converter

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.RectF
import android.util.AttributeSet
import android.view.View
import kotlin.math.atan2

class TreeHeightDiagramView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val density = resources.displayMetrics.density
    private fun dp(value: Float) = value * density

    private val colorGreenDark = Color.parseColor("#1B5E20")
    private val colorGreen = Color.parseColor("#2E7D32")
    private val colorAmber = Color.parseColor("#B45309")
    private val colorGray = Color.parseColor("#757575")
    private val colorTrunk = Color.parseColor("#795548")

    private val dashPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
        color = colorGray
        pathEffect = DashPathEffect(floatArrayOf(dp(6f), dp(4f)), 0f)
    }

    private val sightPuncakPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = colorGreenDark
    }

    private val sightPangkalPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(2f)
        color = colorAmber
    }

    private val trunkPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = colorTrunk
    }

    private val canopyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = colorGreen
    }

    private val observerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.BLACK
    }

    private val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = dp(1.5f)
        color = colorGreenDark
    }

    private val labelGray = textPaint(colorGray, 11f)
    private val labelPuncak = textPaint(colorGreenDark, 12f, bold = true)
    private val labelPangkal = textPaint(colorAmber, 12f, bold = true)
    private val labelHeight = textPaint(colorGreenDark, 12f, bold = true)
    private val labelObserver = textPaint(colorGray, 11f)

    private fun textPaint(paintColor: Int, sizeSp: Float, bold: Boolean = false) =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = paintColor
            textSize = dp(sizeSp)
            isFakeBoldText = bold
        }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)

        val left = paddingLeft.toFloat()
        val top = paddingTop.toFloat()
        val right = width - paddingRight.toFloat()
        val bottom = height - paddingBottom.toFloat()

        // Reserve safe margins so the canopy circle, angle labels, observer
        // label and height-bracket text never get clipped by the view bounds.
        val observerX = left + dp(8f)
        val treeX = right - dp(70f)
        val topY = top + dp(40f)
        val baseY = bottom - dp(8f)
        val eyeY = baseY - (baseY - topY) * 0.35f
        val span = treeX - observerX

        // horizontal distance line at eye level (dashed)
        canvas.drawLine(observerX, eyeY, treeX, eyeY, dashPaint)
        canvas.drawText(
            resources.getString(R.string.diagram_distance),
            observerX + span * 0.62f, eyeY - dp(5f), labelGray
        )

        // sighting lines from observer to top and base of tree
        canvas.drawLine(observerX, eyeY, treeX, topY, sightPuncakPaint)
        canvas.drawLine(observerX, eyeY, treeX, baseY, sightPangkalPaint)

        // angle arcs: up to the top, down to the base
        val anglePuncak = Math.toDegrees(atan2((eyeY - topY).toDouble(), span.toDouble())).toFloat()
        val anglePangkal = Math.toDegrees(atan2((baseY - eyeY).toDouble(), span.toDouble())).toFloat()
        val radius = dp(44f)
        val arcBounds = RectF(observerX - radius, eyeY - radius, observerX + radius, eyeY + radius)
        canvas.drawArc(arcBounds, -anglePuncak, anglePuncak, false, sightPuncakPaint)
        canvas.drawArc(arcBounds, 0f, anglePangkal, false, sightPangkalPaint)

        // each label clears its sight line at the label's far end
        val textTop = resources.getString(R.string.diagram_top)
        val topX = observerX + dp(14f)
        val topEnd = topX + labelPuncak.measureText(textTop) - observerX
        canvas.drawText(textTop, topX, eyeY - topEnd * (eyeY - topY) / span - dp(4f), labelPuncak)
        val textBase = resources.getString(R.string.diagram_base)
        val baseX = observerX + dp(46f)
        val baseEnd = baseX + labelPangkal.measureText(textBase) - observerX
        canvas.drawText(textBase, baseX, eyeY + baseEnd * (baseY - eyeY) / span + dp(14f), labelPangkal)

        // observer point + label
        canvas.drawCircle(observerX, eyeY, dp(4f), observerPaint)
        canvas.drawText(resources.getString(R.string.diagram_you), observerX - dp(6f), eyeY + dp(20f), labelObserver)

        // tree trunk + canopy
        val trunkWidth = dp(6f)
        canvas.drawRect(treeX - trunkWidth / 2, baseY, treeX + trunkWidth / 2, topY, trunkPaint)
        canvas.drawCircle(treeX, topY - dp(12f), dp(20f), canopyPaint)

        // height bracket for total tree height
        val bracketX = treeX + dp(20f)
        canvas.drawLine(bracketX, topY, bracketX, baseY, bracketPaint)
        canvas.drawLine(bracketX - dp(5f), topY, bracketX + dp(5f), topY, bracketPaint)
        canvas.drawLine(bracketX - dp(5f), baseY, bracketX + dp(5f), baseY, bracketPaint)
        canvas.drawText(resources.getString(R.string.diagram_height_1), bracketX + dp(8f), (topY + baseY) / 2 - dp(2f), labelHeight)
        canvas.drawText(resources.getString(R.string.diagram_height_2), bracketX + dp(8f), (topY + baseY) / 2 + dp(14f), labelHeight)
    }
}
