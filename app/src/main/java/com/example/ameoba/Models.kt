package com.example.amoeba

data class Tile(
    var rot: Int = 0,
    var owner: Int = BoardEngine.EMPTY
)

data class GridPoint(
    val x: Int,
    val y: Int
)

data class AmoebaTemplate(
    val id: String,
    val points: List<GridPoint>
)

data class ClaimableAmoeba(
    val owner: Int,
    val id: String,
    val points: List<GridPoint>,
    var claimed: Boolean = false
)

data class PlayerCard(
    val id: String,
    val points: List<GridPoint>,
    var claimed: Boolean = false
)
data class FreeMarker(
    val owner: Int,
    var cell: GridPoint? = null
)
data class Marker(
    val id: String,
    val owner: Int,
    var cell: GridPoint? = null
)