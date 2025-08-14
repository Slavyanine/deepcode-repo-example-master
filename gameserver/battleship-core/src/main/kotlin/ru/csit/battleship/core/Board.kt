package ru.csit.battleship.core

import java.util.Random

typealias GridType = Array<Array<String>>

class Board {
    private val grid: Array<CharArray> = Array(BoardConfig.SIZE) { CharArray(BoardConfig.SIZE) }
    private val ships: MutableList<Ship> = ArrayList()
    private val random: Random

    constructor() : this(Random().nextLong())

    constructor(seed: Long) {
        this.random = Random(seed)
        initBoard()
    }

    private fun initBoard() {
        initializeGrid()
        placeShips()
    }

    private fun initializeGrid() {
        for (i in grid.indices) {
            for (j in grid[i].indices) {
                grid[i][j] = CellSymbols.EMPTY
            }
        }
    }

    fun getGrid(revealShips: Boolean): GridType {
        require(grid.isNotEmpty()) { "Grid is not initialized" }
        
        return Array(BoardConfig.SIZE) { i ->
            Array(BoardConfig.SIZE) { j ->
                when (val cell = grid[i][j]) {
                    CellSymbols.SHIP -> if (revealShips) cell.toString() else CellSymbols.EMPTY.toString()
                    else -> cell.toString()
                }
            }
        }
    }

    private fun placeShips() {
        for (shipSize in BoardConfig.SHIPS) {
            placeShip(shipSize)
        }
    }

    private fun placeShip(shipSize: Int) {
        var placed = false
        var attempts = 0
        val maxAttempts = BoardConfig.SIZE * BoardConfig.SIZE * 10
        
        while (!placed && attempts < maxAttempts) {
            attempts++
            val isHorizontal = random.nextBoolean()
            val x = random.nextInt(BoardConfig.SIZE)
            val y = random.nextInt(BoardConfig.SIZE)
            
            if (canPlaceShip(x, y, shipSize, isHorizontal)) {
                val coordinates = generateShipCoordinates(x, y, shipSize, isHorizontal)
                ships.add(Ship(coordinates))
                markShipOnGrid(coordinates)
                placed = true
            }
        }
        
        if (!placed) {
            throw IllegalStateException("Cannot place ship of size $shipSize after $maxAttempts attempts")
        }
    }

    private fun generateShipCoordinates(startX: Int, startY: Int, size: Int, isHorizontal: Boolean): List<Coordinate> {
        return (0 until size).map { offset ->
            if (isHorizontal) {
                Coordinate(startX + offset, startY)
            } else {
                Coordinate(startX, startY + offset)
            }
        }
    }

    private fun canPlaceShip(x: Int, y: Int, size: Int, isHorizontal: Boolean): Boolean {
        val endX = if (isHorizontal) x + size - 1 else x
        val endY = if (isHorizontal) y else y + size - 1
        
        if (!isValidCoordinate(x, y) || !isValidCoordinate(endX, endY)) {
            return false
        }

        for (i in 0 until size) {
            val currentX = if (isHorizontal) x + i else x
            val currentY = if (isHorizontal) y else y + i
            
            if (grid[currentX][currentY] != CellSymbols.EMPTY) {
                return false
            }
        }

        return isBufferZoneClear(x, y, endX, endY)
    }

    private fun isBufferZoneClear(startX: Int, startY: Int, endX: Int, endY: Int): Boolean {
        val minX = (startX - 1).coerceAtLeast(0)
        val maxX = (endX + 1).coerceAtMost(BoardConfig.SIZE - 1)
        val minY = (startY - 1).coerceAtLeast(0)
        val maxY = (endY + 1).coerceAtMost(BoardConfig.SIZE - 1)

        for (i in minX..maxX) {
            for (j in minY..maxY) {
                if (i in startX..endX && j in startY..endY) {
                    continue
                }
                if (grid[i][j] != CellSymbols.EMPTY) {
                    return false
                }
            }
        }
        return true
    }

    private fun isValidCoordinate(x: Int, y: Int): Boolean {
        return x in 0 until BoardConfig.SIZE && y in 0 until BoardConfig.SIZE
    }

    private fun markShipOnGrid(coordinates: List<Coordinate>) {
        coordinates.forEach { coordinate ->
            grid[coordinate.x][coordinate.y] = CellSymbols.SHIP
        }
    }

    private fun markSunkShip(ship: Ship) {
        val minRow = ship.coordinates.minOf { it.x }
        val maxRow = ship.coordinates.maxOf { it.x }
        val minCol = ship.coordinates.minOf { it.y }
        val maxCol = ship.coordinates.maxOf { it.y }

        for (row in (minRow - 1)..(maxRow + 1)) {
            for (col in (minCol - 1)..(maxCol + 1)) {
                if (isValidCoordinate(row, col) && 
                    !ship.coordinates.contains(Coordinate(row, col)) &&
                    grid[row][col] == CellSymbols.EMPTY) {
                    grid[row][col] = CellSymbols.MISS
                }
            }
        }
    }

    fun takeShot(x: Int, y: Int): Boolean {
        require(isValidCoordinate(x, y)) { "Coordinates ($x, $y) are out of bounds" }
        
        return when (grid[x][y]) {
            CellSymbols.SHIP -> {
                grid[x][y] = CellSymbols.HIT
                processShipHit(x, y)
            }
            CellSymbols.EMPTY -> {
                grid[x][y] = CellSymbols.MISS
                false
            }
            else -> false
        }
    }

    private fun processShipHit(x: Int, y: Int): Boolean {
        val hitShip = ships.find { it.contains(x, y) } ?: return false
        
        hitShip.hit()
        if (hitShip.isSunk) {
            markSunkShip(hitShip)
        }
        return true
    }

    fun allShipsSunk(): Boolean = ships.all { it.isSunk }

    fun printBoard(revealShips: Boolean) {
        println("  ${(0 until BoardConfig.SIZE).joinToString(" ")}")
        for (i in grid.indices) {
            print("$i ")
            for (j in grid[i].indices) {
                val cell = grid[i][j]
                val displayChar = if (cell == CellSymbols.SHIP && !revealShips) CellSymbols.EMPTY else cell
                print("$displayChar ")
            }
            println()
        }
    }

    object CellSymbols {
        const val SHIP = 'S'
        const val HIT = 'X'
        const val MISS = 'O'
        const val EMPTY = '.'
    }
}

object BoardConfig {
    const val SIZE = 10
    val SHIPS = arrayOf(4, 3, 3, 2, 2, 2, 1, 1, 1, 1)
}