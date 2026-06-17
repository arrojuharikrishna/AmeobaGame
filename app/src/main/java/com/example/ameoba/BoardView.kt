package com.example.amoeba

import android.content.Context
import android.graphics.*
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.math.abs
import kotlin.math.min

class BoardView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    interface Listener {
        fun onPreviewStateChanged(isPreviewing: Boolean)
        fun onBoardStateChanged()
    }

    val engine = BoardEngine()
    var listener: Listener? = null

    private var selectedMarkerOwner: Int? = null
    private var draggingMarker = false
    private var dragMarkerX = 0f
    private var dragMarkerY = 0f
    private var cellSize = 0f
    private var offsetX = 0f
    private var offsetY = 0f
    private var dragStartX = 0f
    private var dragStartY = 0f
    private var claimAnimPoints: List<GridPoint>? = null
    private var claimAnimOwner: Int = BoardEngine.EMPTY
    private var claimAnimProgress = 0f
    private var claimAnimRunning = false
    private var claimAnimTargetX = 0f
    private var claimAnimTargetY = 0f
    private val claimGlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 10f
        alpha = 220
    }
    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 2f
    }
    fun animateClaimToScore(
        amoeba: BoardEngine.ClaimableAmoebaWithOwner,
        targetX: Float,
        targetY: Float,
        onEnd: (() -> Unit)? = null
    ) {
        claimAnimPoints = amoeba.points
        claimAnimOwner = amoeba.owner
        claimAnimProgress = 0f
        claimAnimRunning = true
        claimAnimTargetX = targetX
        claimAnimTargetY = targetY

        val startTime = System.currentTimeMillis()
        val duration = 700L

        post(object : Runnable {
            override fun run() {
                val elapsed = System.currentTimeMillis() - startTime
                claimAnimProgress = (elapsed / duration.toFloat()).coerceIn(0f, 1f)
                invalidate()

                if (claimAnimProgress < 1f) {
                    postOnAnimation(this)
                } else {
                    claimAnimRunning = false
                    claimAnimPoints = null
                    invalidate()
                    onEnd?.invoke()
                }
            }
        })
    }
    private val bluePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E90FF")
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val clearPreviewPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
        style = Paint.Style.STROKE
        strokeWidth = 4f
        alpha = 160
    }

    private val redPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DC143C")
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val componentBluePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E90FF")
        style = Paint.Style.STROKE
        strokeWidth = 4f
        alpha = 130
    }

    private val componentRedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DC143C")
        style = Paint.Style.STROKE
        strokeWidth = 4f
        alpha = 130
    }

    private val matchedPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#18A558")
        style = Paint.Style.STROKE
        strokeWidth = 7f
    }

    private val vertexDotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.FILL
    }

    private val squareLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.GRAY
        textSize = 20f
        textAlign = Paint.Align.CENTER
    }

    private val vertexLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.DKGRAY
        textSize = 16f
        textAlign = Paint.Align.LEFT
    }

    private val matchedTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#18A558")
        textSize = 40f
        textAlign = Paint.Align.CENTER
        typeface = Typeface.DEFAULT_BOLD
    }

    private val blueMarkerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#1E90FF")
        style = Paint.Style.FILL
    }

    private val redMarkerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#DC143C")
        style = Paint.Style.FILL
    }

    private val markerInnerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        style = Paint.Style.FILL
    }

    private val markerXPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.BLACK
        style = Paint.Style.STROKE
        strokeWidth = 6f
    }

    private val lockedCellPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.LTGRAY
        style = Paint.Style.STROKE
        strokeWidth = 3f
        alpha = 100
    }

    private fun markerSlotY(): Float = offsetY + cellSize * BoardEngine.GRID_SIZE + 70f
    private fun markerSlotP1X(): Float = width * 0.35f
    private fun markerSlotP2X(): Float = width * 0.65f

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val boardPx = min(w, h - 220).toFloat()
        cellSize = boardPx / BoardEngine.GRID_SIZE
        offsetX = (w - boardPx) / 2f
        offsetY = ((h - 220) - boardPx) / 2f + 80f
    }
    private fun drawClaimAnimation(canvas: Canvas) {
        val pts = claimAnimPoints ?: return
        if (!claimAnimRunning) return

        claimGlowPaint.color =
            if (claimAnimOwner == BoardEngine.PLAYER_1) Color.parseColor("#1E90FF")
            else Color.parseColor("#DC143C")

        val boardPoints = pts.map {
            PointF(
                offsetX + it.x * cellSize,
                offsetY + it.y * cellSize
            )
        }

        val centerX = boardPoints.map { it.x }.average().toFloat()
        val centerY = boardPoints.map { it.y }.average().toFloat()

        val flyX = centerX + (claimAnimTargetX - centerX) * claimAnimProgress
        val flyY = centerY + (claimAnimTargetY - centerY) * claimAnimProgress
        val scale = 1f - 0.65f * claimAnimProgress
        val alpha = (255 * (1f - 0.15f * claimAnimProgress)).toInt()

        claimGlowPaint.alpha = alpha

        for (i in boardPoints.indices) {
            for (j in i + 1 until boardPoints.size) {
                if (isAdjacent(pts[i], pts[j])) {
                    val p1 = boardPoints[i]
                    val p2 = boardPoints[j]

                    val x1 = flyX + (p1.x - centerX) * scale
                    val y1 = flyY + (p1.y - centerY) * scale
                    val x2 = flyX + (p2.x - centerX) * scale
                    val y2 = flyY + (p2.y - centerY) * scale

                    canvas.drawLine(x1, y1, x2, y2, claimGlowPaint)
                }
            }
        }
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        canvas.drawColor(Color.WHITE)
        drawTiles(canvas)
        drawDebugComponents(canvas)
//        drawMatchedAmoebas(canvas)
        drawClaimAnimation(canvas)
        drawGrid(canvas)
        drawFreeMarkers(canvas)
//        drawSquareNumbers(canvas)
//        drawVertexNumbers(canvas)
    }

    private fun drawFreeMarkers(canvas: Canvas) {
        val outerRadius = 30f
        val innerRadius = 18f
        val xHalf = 12f
        val markerGap = 150f

        // Fixed 4 slots, always based on full list order â€” never shifts
        val allMarkers = engine.freeMarkers
        val totalWidth = (allMarkers.size - 1) * markerGap
        val startX = (width / 2f) - (totalWidth / 2f)

        allMarkers.forEachIndexed { index, marker ->
            val circlePaint =
                if (marker.owner == BoardEngine.PLAYER_1) blueMarkerPaint else redMarkerPaint

            val center = if (draggingMarker && selectedMarkerOwner == marker.owner && marker.cell == null) {
                PointF(dragMarkerX, dragMarkerY)
            } else {
                marker.cell?.let {
                    PointF(
                        offsetX + it.x * cellSize + cellSize / 2f,
                        offsetY + it.y * cellSize + cellSize / 2f
                    )
                } ?: PointF(startX + index * markerGap, markerSlotY())
            }

            canvas.drawCircle(center.x, center.y, outerRadius, circlePaint)
            canvas.drawCircle(center.x, center.y, innerRadius, markerInnerPaint)
            canvas.drawLine(center.x - xHalf, center.y - xHalf, center.x + xHalf, center.y + xHalf, markerXPaint)
            canvas.drawLine(center.x + xHalf, center.y - xHalf, center.x - xHalf, center.y + xHalf, markerXPaint)
        }
    }

    private fun hitMarkerSlot(x: Float, y: Float): Int? {
        val slotY = markerSlotY()
        val radius = 45f
        val markerGap = 150f

        val allMarkers = engine.freeMarkers
        val totalWidth = (allMarkers.size - 1) * markerGap
        val startX = (width / 2f) - (totalWidth / 2f)

        allMarkers.forEachIndexed { index, marker ->
            if (marker.cell != null) return@forEachIndexed  // already placed, skip
            val slotX = startX + index * markerGap
            val dx = x - slotX
            val dy = y - slotY
            if (dx * dx + dy * dy <= radius * radius) {
                return marker.owner
            }
        }

        return null
    }



    private fun drawTiles(canvas: Canvas) {
        for (y in 0 until BoardEngine.GRID_SIZE) {
            for (x in 0 until BoardEngine.GRID_SIZE) {
                drawTile(canvas, x, y)
            }
        }
    }

    private fun drawTile(canvas: Canvas, x: Int, y: Int) {
        val cell = engine.board[y][x]
        var rot = cell.rot
        var paint = gridPaint

        val isLocked = engine.lockedCells.containsKey(GridPoint(x, y))
        val preview = engine.previewCell
        val isPreviewed = engine.isPreviewing && preview?.x == x && preview.y == y

        when {
            isPreviewed && cell.owner == BoardEngine.EMPTY -> {
                rot = engine.previewRot
                paint = if (engine.currentPlayer == BoardEngine.PLAYER_1) bluePaint else redPaint
            }
            isPreviewed && cell.owner != BoardEngine.EMPTY -> {
                rot = engine.previewRot
                paint = clearPreviewPaint
            }
        }

        BoardEngine.ROT_TO_CORNERS[rot]?.forEach { c ->
            drawCornerArc(canvas, x, y, c, paint)
        }

        if (isLocked) {
            BoardEngine.ROT_TO_CORNERS[cell.rot]?.forEach { c ->
                drawCornerArc(canvas, x, y, c, lockedCellPaint)
            }
        }
    }

    private fun drawCornerArc(canvas: Canvas, x: Int, y: Int, corner: Int, paint: Paint) {
        val ix = x + if (corner == BoardEngine.TR || corner == BoardEngine.BR) 1 else 0
        val iy = y + if (corner == BoardEngine.BL || corner == BoardEngine.BR) 1 else 0

        val cx = offsetX + ix * cellSize
        val cy = offsetY + iy * cellSize
        val radius = cellSize * 0.5f

        val rect = RectF(cx - radius, cy - radius, cx + radius, cy + radius)
        val start = (corner * 90).toFloat()
        canvas.drawArc(rect, start, 90f, false, paint)
    }

    private fun drawGrid(canvas: Canvas) {
        for (x in 0 until BoardEngine.GRID_SIZE) {
            for (y in 0 until BoardEngine.GRID_SIZE) {
                val left = offsetX + x * cellSize
                val top = offsetY + y * cellSize
                canvas.drawRect(left, top, left + cellSize, top + cellSize, gridPaint)
            }
        }
    }

    private fun drawSquareNumbers(canvas: Canvas) {
        for (y in 0 until BoardEngine.GRID_SIZE) {
            for (x in 0 until BoardEngine.GRID_SIZE) {
                val cx = offsetX + x * cellSize + cellSize / 2f
                val cy = offsetY + y * cellSize + cellSize / 2f
                canvas.drawText("$x,$y", cx, cy + 6f, squareLabelPaint)
            }
        }
    }

    private fun drawVertexNumbers(canvas: Canvas) {
        for (y in 0..BoardEngine.GRID_SIZE) {
            for (x in 0..BoardEngine.GRID_SIZE) {
                val px = offsetX + x * cellSize
                val py = offsetY + y * cellSize
                canvas.drawCircle(px, py, 3.5f, vertexDotPaint)
                canvas.drawText("($x,$y)", px + 4f, py - 4f, vertexLabelPaint)
            }
        }
    }

    private fun drawDebugComponents(canvas: Canvas) {
        engine.debugComponents.forEach { component ->
            val paint = when {
                component.matchedTemplateId.isNotEmpty() -> matchedPaint
                component.owner == BoardEngine.PLAYER_1 -> componentBluePaint
                else -> componentRedPaint
            }

            val points = component.rawPoints

            for (i in points.indices) {
                for (j in i + 1 until points.size) {
                    if (isAdjacent(points[i], points[j])) {
                        val p1x = offsetX + points[i].x * cellSize
                        val p1y = offsetY + points[i].y * cellSize
                        val p2x = offsetX + points[j].x * cellSize
                        val p2y = offsetY + points[j].y * cellSize
                        canvas.drawLine(p1x, p1y, p2x, p2y, paint)
                    }
                }
            }

            if (component.matchedTemplateId.isNotEmpty() && points.isNotEmpty()) {
                val centerX = points.map { it.x }.average().toFloat()
                val centerY = points.map { it.y }.average().toFloat()
                canvas.drawText(
                    component.matchedTemplateId,
                    offsetX + centerX * cellSize,
                    offsetY + centerY * cellSize - 10f,
                    matchedTextPaint
                )
            }
        }
    }

    private fun drawMatchedAmoebas(canvas: Canvas) {
        engine.matchedAmoebas.forEach { amoeba ->
            val paint = if (amoeba.owner == BoardEngine.PLAYER_1) bluePaint else redPaint
            val pts = amoeba.points

            for (i in pts.indices) {
                for (j in i + 1 until pts.size) {
                    if (isAdjacent(pts[i], pts[j])) {
                        val p1x = offsetX + pts[i].x * cellSize
                        val p1y = offsetY + pts[i].y * cellSize
                        val p2x = offsetX + pts[j].x * cellSize
                        val p2y = offsetY + pts[j].y * cellSize
                        canvas.drawLine(p1x, p1y, p2x, p2y, paint)
                    }
                }
            }
        }
    }

    private fun isAdjacent(a: GridPoint, b: GridPoint): Boolean {
        return abs(a.x - b.x) <= 1 && abs(a.y - b.y) <= 1
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                dragStartX = event.x
                dragStartY = event.y

                val hitMarker = hitMarkerSlot(event.x, event.y)
                if (hitMarker != null) {
                    selectedMarkerOwner = hitMarker
                    draggingMarker = true
                    dragMarkerX = event.x
                    dragMarkerY = event.y
                    invalidate()
                    return true
                }

                val cell = screenToCell(event.x, event.y) ?: return true
                val preview = engine.previewCell
                val tappedPreviewedCell =
                    engine.isPreviewing &&
                            preview?.x == cell.x &&
                            preview.y == cell.y

                if (tappedPreviewedCell) {
                    if (!engine.markerPlacedThisTurn) {   // â† block rotation after marker placed
                        engine.previewRot = (engine.previewRot + 1) % 4
                        invalidate()
                    }
                    return true
                }

                if (engine.startPreview(cell.x, cell.y)) {
                    listener?.onPreviewStateChanged(true)
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                if (draggingMarker) {
                    dragMarkerX = event.x
                    dragMarkerY = event.y
                    invalidate()
                }
                return true
            }

            MotionEvent.ACTION_UP -> {
                if (draggingMarker) {
                    val owner = selectedMarkerOwner
                    val cell = screenToCell(event.x, event.y)

                    draggingMarker = false
                    selectedMarkerOwner = null

                    if (owner != null && cell != null) {
                        val placed = engine.placeFreeMarker(owner, cell)
                        if (placed) {
                            listener?.onBoardStateChanged()
                        }
                    }

                    invalidate()
                    return true
                }

                return true
            }

            MotionEvent.ACTION_CANCEL -> {
                if (draggingMarker) {
                    draggingMarker = false
                    selectedMarkerOwner = null
                    invalidate()
                    return true
                }
            }
        }

        return super.onTouchEvent(event)
    }

    fun confirmMove() {
        if (engine.confirmMove()) {
            listener?.onPreviewStateChanged(false)
            listener?.onBoardStateChanged()
            invalidate()
        }
    }

    fun cancelMove() {
        engine.cancelMove()
        listener?.onPreviewStateChanged(false)
        invalidate()
    }

    fun claimAmoeba(player: Int, amoebaId: String): Boolean {
        val success = engine.claimAmoeba(player, amoebaId)
        if (success) {
            listener?.onPreviewStateChanged(false)
            listener?.onBoardStateChanged()
            invalidate()
        }
        return success
    }

    private fun screenToCell(x: Float, y: Float): GridPoint? {
        val gx = ((x - offsetX) / cellSize).toInt()
        val gy = ((y - offsetY) / cellSize).toInt()
        if (gx !in 0 until BoardEngine.GRID_SIZE || gy !in 0 until BoardEngine.GRID_SIZE) return null
        return GridPoint(gx, gy)
    }
}