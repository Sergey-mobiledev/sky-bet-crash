package com.skybet.crash.ui.game

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.skybet.crash.R
import com.skybet.crash.data.model.ItemBlock
import com.skybet.crash.data.model.ItemBlockCoordinators

class SkyBetCrashView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private var back: Drawable? = null
    private var icon: Drawable? = null
    private var iconStart: Int? = null
    private var iconTop: Int? = null
    private var iconEnd: Int? = null
    private var iconBottom: Int? = null

    private var block: Drawable? = null
    private var currentBlockItem: ItemBlock? = null
    private var blockCoordinators = mutableListOf<ItemBlockCoordinators>()
    private val deviceDensity by lazy { context.resources.displayMetrics.density }
    private var progressField = 0
    private var animatorExplosion: ValueAnimator? = null
    private var blockWidthPx = 0
    private var blockHeightPx = 0
    private var invalidateScheduled = false
    private val explosionFrames: List<Drawable?> by lazy {
        listOf(
            ContextCompat.getDrawable(context, R.drawable.explosion_1),
            ContextCompat.getDrawable(context, R.drawable.explosion_2),
            ContextCompat.getDrawable(context, R.drawable.explosion_3),
            ContextCompat.getDrawable(context, R.drawable.explosion_4),
            ContextCompat.getDrawable(context, R.drawable.explosion_5),
            ContextCompat.getDrawable(context, R.drawable.explosion_6)
        )
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        drawBack(canvas)
        drawIconPlane(canvas)
        drawBlocks(canvas)
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        super.onMeasure(widthMeasureSpec, heightMeasureSpec)
        val desiredWidth = 2 * 100 + suggestedMinimumWidth
        val desiredHeight = 2 * 100 + suggestedMinimumHeight
        val width = resolveSizeAndState(desiredWidth, widthMeasureSpec, 0)
        val height = resolveSizeAndState(desiredHeight, heightMeasureSpec, 0)
        setMeasuredDimension(width, height)
    }

    fun initGame(
        planeResourceId: Int,
        levelResourceId: Int,
        block: ItemBlock,
        coordinators: List<ItemBlockCoordinators>
    ) {
        clearView()
        back = ContextCompat.getDrawable(context, levelResourceId)
        icon = ContextCompat.getDrawable(context, planeResourceId)
        this.block = ContextCompat.getDrawable(context, block.imageResource)
        currentBlockItem = block
        blockWidthPx = (block.size.width * deviceDensity).toInt()
        blockHeightPx = (block.size.height * deviceDensity).toInt()
        blockCoordinators = coordinators.toMutableList()
        requestFrameInvalidate()
    }

    fun updateIconCoordinators(start: Int, top: Int, end: Int, bottom: Int) {
        iconStart = start
        iconTop = top
        iconEnd = end
        iconBottom = bottom
        requestFrameInvalidate()
    }

    private fun clearView() {
        iconStart = null
        iconTop = null
        iconEnd = null
        iconBottom = null
        progressField = 0
        animatorExplosion?.cancel()
        block = null
        blockWidthPx = 0
        blockHeightPx = 0
        requestFrameInvalidate()
    }

    fun updateProgressField(value: Int) {
        progressField = value
        requestFrameInvalidate()
    }

    private fun drawIconPlane(canvas: Canvas) {
        if (iconStart != null && iconTop != null && iconEnd != null && iconBottom != null) {
            icon?.setBounds(
                iconStart!!,
                iconTop!!,
                iconEnd!!,
                iconBottom!!
            )
        } else {
            icon?.setBounds(
                width / 12,
                height / 2 - (40 * deviceDensity).toInt(),
                width / 12 + (80 * deviceDensity).toInt(),
                height / 2 + (40 * deviceDensity).toInt()
            )
        }
        icon?.draw(canvas)
    }

    private fun drawBack(canvas: Canvas) {
        back?.setBounds(
            0 - progressField,
            0,
            this.width * 3 - progressField,
            this.height
        )
        back?.draw(canvas)
        val endFirst = this.width * 3 - progressField
        val endSecond = endFirst + this.width * 3
        if (endFirst < this.width) {
            back?.setBounds(
                endFirst,
                0,
                endSecond,
                this.height
            )
            back?.draw(canvas)
        }
    }

    private fun drawBlocks(canvas: Canvas) {
        val drawableBlock = block ?: return
        val widthPx = if (blockWidthPx != 0) blockWidthPx else (70 * deviceDensity).toInt()
        val heightPx = if (blockHeightPx != 0) blockHeightPx else (70 * deviceDensity).toInt()

        blockCoordinators.forEach {
            val start = it.start - progressField
            drawableBlock.setBounds(
                start,
                it.top,
                start + widthPx,
                it.top + heightPx
            )
            drawableBlock.draw(canvas)
        }
        val endFirst = this.width * 3 - progressField
        if (endFirst < this.width) {
            blockCoordinators.forEach {
                if (it.start > this.width) return@forEach
                val start = endFirst + it.start
                drawableBlock.setBounds(
                    start,
                    it.top,
                    start + widthPx,
                    it.top + heightPx
                )
                drawableBlock.draw(canvas)
            }
        }
    }

    fun gameOver() {
        icon = explosionFrames.firstOrNull()
        animatorExplosion = ValueAnimator.ofFloat(0f, 100f).apply {
            duration = 700
            addUpdateListener {
                val value = it.animatedValue as Float
                icon = when {
                    value >= 84 -> explosionFrames.getOrNull(5)
                    value >= 63 -> explosionFrames.getOrNull(4)
                    value >= 47 -> explosionFrames.getOrNull(3)
                    value >= 31 -> explosionFrames.getOrNull(2)
                    value >= 16 -> explosionFrames.getOrNull(1)
                    else -> explosionFrames.getOrNull(0)
                }
                if (value == 100f) {
                    icon = null

                }
                requestFrameInvalidate()
            }
        }
        animatorExplosion?.start()
    }

    private fun requestFrameInvalidate() {
        if (invalidateScheduled) return
        invalidateScheduled = true
        postOnAnimation {
            invalidateScheduled = false
            invalidate()
        }
    }
}