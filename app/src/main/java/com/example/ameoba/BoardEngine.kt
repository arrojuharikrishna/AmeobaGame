package com.example.amoeba

import kotlin.math.abs

class BoardEngine {

    companion object {
        const val GRID_SIZE = 7
        const val EMPTY = 0
        const val PLAYER_1 = 1
        const val PLAYER_2 = 2

        const val TL = 0
        const val TR = 1
        const val BR = 2
        const val BL = 3

        const val WIN_SCORE = 10

        val ROT_TO_CORNERS = mapOf(
            0 to listOf(TL, BR),
            1 to listOf(TR, BL),
            2 to listOf(BR, TL),
            3 to listOf(BL, TR)
        )

        val AMOEBA_TEMPLATES = listOf(

            // â”€â”€ SIZE 3 â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            // /\ peak
            AmoebaTemplate("v_shape",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,0))),

            // diagonal line
            AmoebaTemplate("stair_3",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,2))),

            // â”€â”€ SIZE 4 â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            // Z shape (like the card image)
            AmoebaTemplate("z_shape",
                listOf(GridPoint(0,2), GridPoint(1,1), GridPoint(2,0), GridPoint(3,1))),

            // N shape â€” zigzags back on itself
            AmoebaTemplate("n_shape",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(0,2), GridPoint(1,3))),

            // straight diagonal
            AmoebaTemplate("stair_4",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,2), GridPoint(3,3))),

            // â”€â”€ SIZE 5 â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            // W flat zigzag
            AmoebaTemplate("w_shape",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,0), GridPoint(3,1), GridPoint(4,0))),

            // arch /\
            AmoebaTemplate("arch_5",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,2), GridPoint(3,1), GridPoint(4,0))),

            // S curve
            AmoebaTemplate("s_shape",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(0,2), GridPoint(1,3), GridPoint(2,2))),

            // straight diagonal
            AmoebaTemplate("stair_5",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,2), GridPoint(3,3), GridPoint(4,4))),

            // â”€â”€ SIZE 6 â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            // flat zigzag
            AmoebaTemplate("zigzag_6",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,0), GridPoint(3,1), GridPoint(4,0), GridPoint(5,1))),

            // wave â€” arch + descending tail
            AmoebaTemplate("wave_6",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,2), GridPoint(3,1), GridPoint(4,0), GridPoint(5,1))),

            // N extended
            AmoebaTemplate("n_shape_6",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(0,2), GridPoint(1,3), GridPoint(2,2), GridPoint(3,1))),

            // straight diagonal
            AmoebaTemplate("stair_6",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,2), GridPoint(3,3), GridPoint(4,4), GridPoint(5,5))),

            // â”€â”€ SIZE 7 â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€â”€
            // S loop â€” closed S curve
            AmoebaTemplate("s_shape_7",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(0,2), GridPoint(1,3), GridPoint(2,2), GridPoint(3,1), GridPoint(2,0))),

            // wave with upturn
            AmoebaTemplate("wave_7",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,2), GridPoint(3,1), GridPoint(4,0), GridPoint(5,1), GridPoint(4,2))),

            // mountain â€” up and back down
            AmoebaTemplate("mountain_7",
                listOf(GridPoint(0,0), GridPoint(1,1), GridPoint(2,2), GridPoint(3,3), GridPoint(2,4), GridPoint(1,3), GridPoint(0,2))),
        )
    }

    data class ClaimableAmoebaWithOwner(
        val owner: Int,
        val id: String,
        val points: List<GridPoint>
    )

    data class VertexComponent(
        val owner: Int,
        val rawPoints: List<GridPoint>,
        val normalizedPoints: List<GridPoint>,
        val matchedTemplateId: String = ""
    )
    var lastClaimedAmoeba: ClaimableAmoebaWithOwner? = null
    val board = Array(GRID_SIZE) { Array(GRID_SIZE) { Tile() } }
    var tileCommittedThisTurn = false
    var markerPlacedThisTurn = false
    var markerPlacedCellThisTurn: GridPoint? = null
    var claimUsedThisTurn = false
    var currentPlayer = PLAYER_1
    var previewCell: GridPoint? = null
    var previewRot = 0
    val lastPlayedCell = mutableMapOf<Int, GridPoint?>()
    var isPreviewing = false
    val lockedCells = mutableMapOf<GridPoint, Int>()
    var gameFinished = false
    var winner = EMPTY

    val scores = mutableMapOf(
        PLAYER_1 to 0,
        PLAYER_2 to 0
    )

    val playerCards = mutableMapOf(
        PLAYER_1 to mutableListOf<PlayerCard>(),
        PLAYER_2 to mutableListOf<PlayerCard>()
    )

    val claimableAmoebas = mutableListOf<ClaimableAmoeba>()
    val matchedAmoebas = mutableListOf<ClaimableAmoebaWithOwner>()
    val debugComponents = mutableListOf<VertexComponent>()

    val freeMarkers = mutableListOf(
        FreeMarker(PLAYER_1, null),
        FreeMarker(PLAYER_1, null),  // â† add
        FreeMarker(PLAYER_2, null),
        FreeMarker(PLAYER_2, null)   // â† add
    )

    init {
        initBoard()
        dealCards()
    }

    fun getMarker(owner: Int): FreeMarker? {
        return freeMarkers.firstOrNull { it.owner == owner && it.cell == null }
    }
    fun placeFreeMarker(owner: Int, cell: GridPoint): Boolean {
        if (gameFinished) return false
        if (owner != currentPlayer) return false
        if (markerPlacedThisTurn) return false

        val validCell = lastPlayedCell[owner] ?: previewCell
        if (cell != validCell) return false

        if (cell.x !in 0 until GRID_SIZE || cell.y !in 0 until GRID_SIZE) return false
        if (lockedCells.containsKey(cell)) return false

        val marker = getMarker(owner) ?: return false
        if (marker.cell != null) return false

        marker.cell = cell
        lockedCells[cell] = 4
        markerPlacedThisTurn = true
        markerPlacedCellThisTurn = cell
        return true
    }

    private fun advanceLocks() {
        val expiredOwners = mutableListOf<Int>()
        val iterator = lockedCells.iterator()

        while (iterator.hasNext()) {
            val entry = iterator.next()
            val newValue = entry.value - 1

            if (newValue <= 0) {
                val cell = entry.key
                freeMarkers.firstOrNull { it.cell == cell }?.let { marker ->
                    expiredOwners.add(marker.owner)
                    marker.cell = null
                }
                iterator.remove()
            } else {
                entry.setValue(newValue)
            }
        }
    }

    fun initBoard() {
        for (y in 0 until GRID_SIZE) {
            for (x in 0 until GRID_SIZE) {
                val rot = if (y % 2 == 0) {
                    if (x % 2 == 0) 0 else 3
                } else {
                    if (x % 2 == 0) 1 else 2
                }
                board[y][x] = Tile(rot = rot, owner = EMPTY)
            }
        }
    }

    fun startPreview(x: Int, y: Int): Boolean {
        if (gameFinished) return false
        if (markerPlacedThisTurn) return false
        if (tileCommittedThisTurn) return false
        if (x !in 0 until GRID_SIZE || y !in 0 until GRID_SIZE) return false

        val cell = GridPoint(x, y)
        if (lockedCells.containsKey(cell)) return false
        if (freeMarkers.any { it.cell == cell }) return false

        previewCell = cell
        previewRot = board[y][x].rot
        isPreviewing = true
        lastPlayedCell[currentPlayer] = null
        return true
    }
    fun updatePreviewByDrag(dx: Float, dy: Float) {
        val cell = previewCell ?: return
        val steps = determineRotationSteps(dx, dy)
        previewRot = (board[cell.y][cell.x].rot + steps) % 4
    }

    private fun determineRotationSteps(dx: Float, dy: Float): Int {
        return if (abs(dx) > abs(dy)) {
            if (dx > 0) 1 else 3
        } else {
            2
        }
    }

    fun confirmMove(): Boolean {
        if (isPreviewing) {
            val success = commitPreviewMove(changeTurn = false)
            if (!success) return false
            detectAmoebas()
        }

        val didAnythingThisTurn =
            tileCommittedThisTurn || markerPlacedThisTurn || claimUsedThisTurn

        if (!didAnythingThisTurn) return false

        currentPlayer = if (currentPlayer == PLAYER_1) PLAYER_2 else PLAYER_1
        markerPlacedThisTurn = false
        tileCommittedThisTurn = false
        claimUsedThisTurn = false
        clearPreview()
        lastPlayedCell.clear()
        markerPlacedCellThisTurn = null
        return true
    }
    fun cancelMove() {
        clearPreview()

        val markerCell = markerPlacedCellThisTurn
        if (markerCell != null) {
            freeMarkers.firstOrNull { it.owner == currentPlayer && it.cell == markerCell }?.let { marker ->
                marker.cell = null
            }
            lockedCells.remove(markerCell)
            markerPlacedThisTurn = false
            markerPlacedCellThisTurn = null
        }
    }

    fun clearPreview() {
        isPreviewing = false
        previewCell = null
    }

    private fun commitPreviewMove(changeTurn: Boolean): Boolean {
        val cell = previewCell ?: return false
        if (gameFinished) return false

        val tile = board[cell.y][cell.x]

        if (tile.owner == EMPTY) {
            tile.rot = previewRot
            tile.owner = currentPlayer
        } else {
            tile.owner = EMPTY
            tile.rot = previewRot
        }

        lastPlayedCell[currentPlayer] = cell
        tileCommittedThisTurn = true   // â† track that a tile was played
        clearPreview()
        advanceLocks()

        return true
    }
    fun claimAmoeba(player: Int, amoebaId: String): Boolean {
        if (gameFinished) return false
        if (player != currentPlayer) return false
        if (claimUsedThisTurn) return false

        val hadPreview = isPreviewing
        var committedForClaim = false

        if (isPreviewing) {
            val committed = commitPreviewMove(changeTurn = false)
            if (!committed) return false
            committedForClaim = true
        }

        detectAmoebas()

        val claimable = claimableAmoebas.firstOrNull {
            it.owner == player && it.id == amoebaId && !it.claimed
        }
        val card = playerCards[player]?.firstOrNull {
            it.id == amoebaId && !it.claimed
        }

        if (claimable == null || card == null) {
            if (hadPreview && committedForClaim) {
                val cell = lastPlayedCell[currentPlayer] ?: return false
                val tile = board[cell.y][cell.x]

                previewCell = cell
                previewRot = tile.rot
                isPreviewing = true

                tile.owner = EMPTY
                tileCommittedThisTurn = false
                lastPlayedCell[currentPlayer] = null

                detectAmoebas()
            }
            return false
        }

        card.claimed = true
        claimable.claimed = true
        claimUsedThisTurn = true
        scores[player] = (scores[player] ?: 0) + claimable.points.distinct().size
        val claimed = ClaimableAmoebaWithOwner(
            owner = player,
            id = claimable.id,
            points = claimable.points
        )
        matchedAmoebas.add(claimed)
        lastClaimedAmoeba = claimed

        checkWin(player)
        return true
    }

    private fun checkWin(player: Int) {
        if (gameFinished) return
        if ((scores[player] ?: 0) >= WIN_SCORE) {
            gameFinished = true
            winner = player
        }
    }

    fun resetGame() {
        initBoard()
        scores[PLAYER_1] = 0
        scores[PLAYER_2] = 0
        currentPlayer = PLAYER_1
        gameFinished = false
        winner = EMPTY
        claimableAmoebas.clear()
        matchedAmoebas.clear()
        debugComponents.clear()
        lockedCells.clear()
        clearPreview()
        markerPlacedThisTurn = false
        tileCommittedThisTurn = false
        claimUsedThisTurn = false
        markerPlacedCellThisTurn = null
        freeMarkers.clear()
        freeMarkers.add(FreeMarker(PLAYER_1, null))
        freeMarkers.add(FreeMarker(PLAYER_1, null))  // â† add
        freeMarkers.add(FreeMarker(PLAYER_2, null))
        freeMarkers.add(FreeMarker(PLAYER_2, null))  // â† add
        dealCards()
        detectAmoebas()
        lastPlayedCell.clear()
    }

    private fun isInteriorVertex(v: GridPoint): Boolean {
        return v.x > 0 && v.x < GRID_SIZE && v.y > 0 && v.y < GRID_SIZE
    }

    private fun detectAmoebas() {
        claimableAmoebas.clear()
        debugComponents.clear()

        val allVertices = (collectVertices(PLAYER_1) + collectVertices(PLAYER_2))
            .filter { isInteriorVertex(it) }   // â† exclude edge vertices
        val allEdges = collectEdges(PLAYER_1) + collectEdges(PLAYER_2)

        val components = findVertexComponents(allVertices, allEdges)

        for (component in components) {
            val distinct = component.distinct()
            val normalized = normalizePoints(distinct)

            if (normalized.size < 3) continue

            val id = matchTemplatePoints(normalized)
            if (id.isEmpty()) continue

            for (player in listOf(PLAYER_1, PLAYER_2)) {
                val hasCard = playerCards[player]
                    ?.any { it.id == id && !it.claimed } == true

                if (hasCard) {
                    claimableAmoebas.add(
                        ClaimableAmoeba(
                            owner = player,
                            id = id,
                            points = distinct,
                            claimed = false
                        )
                    )
                }
            }
        }
    }

    private fun verticesForCell(x: Int, y: Int, rot: Int): Pair<GridPoint, GridPoint> {
        return when (rot) {
            0, 2 -> Pair(GridPoint(x + 1, y), GridPoint(x, y + 1))
            else -> Pair(GridPoint(x, y), GridPoint(x + 1, y + 1))
        }
    }

    private fun collectEdges(player: Int): Set<Pair<GridPoint, GridPoint>> {
        val edges = mutableSetOf<Pair<GridPoint, GridPoint>>()

        for (y in 0 until GRID_SIZE) {
            for (x in 0 until GRID_SIZE) {
                val cell = board[y][x]
                if (cell.owner != player) continue

                val (v1, v2) = verticesForCell(x, y, cell.rot)
                edges.add(Pair(v1, v2))
                edges.add(Pair(v2, v1))
            }
        }

        return edges
    }

    private fun collectVertices(player: Int): List<GridPoint> {
        val vertices = mutableListOf<GridPoint>()

        for (y in 0 until GRID_SIZE) {
            for (x in 0 until GRID_SIZE) {
                val cell = board[y][x]
                if (cell.owner != player) continue

                if (cell.rot == 0 || cell.rot == 2) {
                    vertices.add(GridPoint(x + 1, y))
                    vertices.add(GridPoint(x, y + 1))
                } else {
                    vertices.add(GridPoint(x, y))
                    vertices.add(GridPoint(x + 1, y + 1))
                }
            }
        }

        return vertices
    }

    private fun findVertexComponents(
        vertices: List<GridPoint>,
        edges: Set<Pair<GridPoint, GridPoint>>
    ): List<List<GridPoint>> {
        val remaining = vertices.distinct().toMutableList()
        val components = mutableListOf<List<GridPoint>>()

        while (remaining.isNotEmpty()) {
            val stack = mutableListOf(remaining.removeAt(remaining.lastIndex))
            val comp = mutableListOf<GridPoint>()

            while (stack.isNotEmpty()) {
                val v = stack.removeAt(stack.lastIndex)
                if (v in comp) continue
                comp.add(v)

                val neighbours = remaining.filter { r -> edges.contains(Pair(v, r)) }
                neighbours.forEach { remaining.remove(it) }
                stack.addAll(neighbours)
            }

            if (comp.isNotEmpty()) components.add(comp)
        }

        return components
    }

    private fun isAdjacent(a: GridPoint, b: GridPoint): Boolean {
        return abs(a.x - b.x) <= 1 && abs(a.y - b.y) <= 1
    }


    private fun rotatePoint(p: GridPoint, r: Int): GridPoint {
        return when (r) {
            0 -> GridPoint(p.x, p.y)
            1 -> GridPoint(-p.y, p.x)
            2 -> GridPoint(-p.x, -p.y)
            3 -> GridPoint(p.y, -p.x)
            else -> p
        }
    }

    private fun reflectPoint(p: GridPoint): GridPoint {
        return GridPoint(-p.x, p.y)
    }

    private fun canonicalize(points: List<GridPoint>): List<GridPoint> {
        val distinct = points.distinct()
        val minX = distinct.minOf { it.x }
        val minY = distinct.minOf { it.y }
        return distinct.map { GridPoint(it.x - minX, it.y - minY) }
            .sortedWith(compareBy<GridPoint> { it.x }.thenBy { it.y })
    }

    private fun allOrientations(points: List<GridPoint>): List<List<GridPoint>> {
        val variants = mutableListOf<List<GridPoint>>()
        var current = points
        repeat(4) {
            variants.add(canonicalize(current))
            variants.add(canonicalize(current.map { reflectPoint(it) }))
            current = current.map { rotatePoint(it, 1) }
        }
        return variants.distinct()
    }

    private fun matchTemplatePoints(detected: List<GridPoint>): String {
        val detectedCanon = canonicalize(detected)

        for (template in AMOEBA_TEMPLATES.sortedByDescending { it.points.size }) {
            if (template.points.size != detected.distinct().size) continue
            val templateOrientations = allOrientations(template.points)
            if (templateOrientations.any { it == detectedCanon }) {
                return template.id
            }
        }
        return ""
    }

    fun normalizePoints(points: List<GridPoint>): List<GridPoint> {
        val distinct = points.distinct()
        val minX = distinct.minOfOrNull { it.x } ?: 0
        val minY = distinct.minOfOrNull { it.y } ?: 0
        return distinct.map { GridPoint(it.x - minX, it.y - minY) }
            .sortedWith(compareBy<GridPoint> { it.x }.thenBy { it.y })
    }

    private fun dealCards() {
        playerCards[PLAYER_1]?.clear()
        playerCards[PLAYER_2]?.clear()

        val shuffled = AMOEBA_TEMPLATES.map { it }.shuffled()

        // Give each player roughly half the deck
        shuffled.forEachIndexed { index, template ->
            val player = if (index % 2 == 0) PLAYER_1 else PLAYER_2
            playerCards[player]?.add(PlayerCard(id = template.id, points = template.points))
        }
    }
}