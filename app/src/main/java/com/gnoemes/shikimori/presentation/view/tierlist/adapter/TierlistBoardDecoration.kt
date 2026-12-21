package com.gnoemes.shikimori.presentation.view.tierlist.adapter

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.util.TypedValue
import androidx.core.graphics.withClip
import androidx.core.graphics.withTranslation
import androidx.recyclerview.widget.RecyclerView
import com.gnoemes.shikimori.R
import com.gnoemes.shikimori.entity.tierlist.presentation.TierLineRow
import com.gnoemes.shikimori.utils.color
import com.gnoemes.shikimori.utils.colorAttr
import com.gnoemes.shikimori.utils.dp

/**
 * What the board of a tierlist has around its lines ([TierLineAdapterDelegate]), as each tier has several: the ring, the
 * line between two tiers, and the column with the tier's colour and name.
 */
class TierlistBoardDecoration(private val context: Context) : RecyclerView.ItemDecoration() {

    private val ringWidth = context.dp(1).toFloat()
    private val corners = context.dp(8).toFloat()
    private val namePadding = context.dp(TierName.PADDING_DP).toFloat()

    private val columnPaint = Paint()
    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = ringWidth
        color = context.colorAttr(R.attr.colorTileBorder)
    }
    private val linePaint = Paint().apply { color = context.colorAttr(R.attr.colorTileBorder) }

    private val names = HashMap<String, StaticLayout>()

    private val board = RectF()
    private val boardPath = Path()

    /** The lines of one tier that are in the list now. */
    private class ShownTier(val firstLine: TierLineAdapterDelegate.ViewHolder) {
        var lastLine: TierLineAdapterDelegate.ViewHolder = firstLine

        val row: TierLineRow get() = requireNotNull(firstLine.item)
        //an end of the tier that is not in the list now is somewhere past the screen
        val hasStart: Boolean get() = row.isFirst
        val hasEnd: Boolean get() = lastLine.item?.isLast == true

        val top: Float get() = firstLine.itemView.top.toFloat()
        val bottom: Float get() = lastLine.itemView.bottom.toFloat()
        val left: Float get() = firstLine.itemView.left + firstLine.nameColumn.left.toFloat()
        val right: Float get() = firstLine.itemView.left + firstLine.nameColumn.right.toFloat()

        //where the tier starts and ends, its lines past the screen counted too: they are all of one height, but for what the
        //first and the last one have more. Without that the name would move a little when such a line comes in
        val fullTop: Float
            get() = if (hasStart) top else top - row.index * firstLine.lineHeight - firstLine.topExtra
        val fullBottom: Float
            get() = if (hasEnd) bottom
            else bottom + (row.count - 1 - requireNotNull(lastLine.item).index) * lastLine.lineHeight + lastLine.bottomExtra
    }

    override fun onDraw(canvas: Canvas, parent: RecyclerView, state: RecyclerView.State) {
        val tiers = findTiers(parent)
        if (tiers.isEmpty()) return

        val first = tiers.first()
        val last = tiers.last()
        val half = ringWidth / 2
        val line = first.firstLine.itemView
        //where the board goes on past the lines in the list, its corners are out of sight
        board.set(
                line.left + line.paddingLeft - half,
                if (first.hasStart && first.row.isInFirstTier) first.top + half else first.top - corners,
                line.right - line.paddingRight + half,
                if (last.hasEnd && last.row.isInLastTier) last.bottom - half else last.bottom + corners
        )
        boardPath.rewind()
        boardPath.addRoundRect(board, corners, corners, Path.Direction.CW)

        canvas.withClip(boardPath) {
            tiers.forEach { tier ->
                columnPaint.color = context.color(tier.row.tier.color)
                drawRect(tier.left, tier.top, tier.right, tier.bottom, columnPaint)
                if (tier.hasStart && !tier.row.isInFirstTier) drawRect(board.left, tier.top, board.right, tier.top + ringWidth, linePaint)
                drawName(tier, parent)
            }
        }
        canvas.drawRoundRect(board, corners, corners, ringPaint)
    }

    private fun findTiers(parent: RecyclerView): List<ShownTier> {
        val lines = (0 until parent.childCount)
                .mapNotNull { parent.getChildViewHolder(parent.getChildAt(it)) as? TierLineAdapterDelegate.ViewHolder }
                .filter { it.item != null }
                .sortedBy { it.itemView.top }

        val tiers = ArrayList<ShownTier>()
        lines.forEach { line ->
            val tier = tiers.lastOrNull()
            if (tier != null && tier.row.tier.key == line.item?.tier?.key) tier.lastLine = line
            else tiers.add(ShownTier(line))
        }
        return tiers
    }

    private fun Canvas.drawName(tier: ShownTier, parent: RecyclerView) {
        val name = names.getOrPut(tier.row.tier.name) { TierName.of(context, tier.row.tier.name) }
        val top = TierName.top(tier.fullTop, tier.fullBottom, parent.height.toFloat(), name.height.toFloat(), namePadding)

        withTranslation(tier.left + (tier.right - tier.left - name.width) / 2, top) { name.draw(this) }
    }
}

/** A tier's name as it is drawn: in the middle of its column, on as many lines as it takes. */
object TierName {

    const val PADDING_DP = 6

    //the column is 76 dp wide
    private const val WIDTH_DP = 68
    private const val TEXT_SP = 12f
    private const val LINE_SP = 16f

    /**
     * Where the name starts in a tier from [tierTop] to [tierBottom]: in its middle, or, in a tier taller than the [screen],
     * in the middle of the part on it, and it still leaves the screen with the tier.
     */
    fun top(tierTop: Float, tierBottom: Float, screen: Float, height: Float, padding: Float): Float {
        if (tierBottom - tierTop <= screen) return (tierTop + tierBottom - height) / 2
        val middle = (maxOf(tierTop, 0f) + minOf(tierBottom, screen) - height) / 2
        return middle.coerceIn(tierTop + padding, tierBottom - padding - height)
    }

    fun of(context: Context, name: String): StaticLayout {
        val metrics = context.resources.displayMetrics
        val paint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            textSize = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, TEXT_SP, metrics)
            typeface = Typeface.create("sans-serif-medium", Typeface.NORMAL)
            color = context.color(R.color.tier_name)
        }
        val lineHeight = TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, LINE_SP, metrics)
        return StaticLayout.Builder.obtain(name, 0, name.length, paint, context.dp(WIDTH_DP))
                .setAlignment(Layout.Alignment.ALIGN_CENTER)
                .setIncludePad(false)
                .setLineSpacing(lineHeight - paint.getFontMetricsInt(null), 1f)
                .build()
    }
}
