package com.olltaterfx.chessassist

import com.github.bhlangonijr.chesslib.Board
import com.github.bhlangonijr.chesslib.Piece
import com.github.bhlangonijr.chesslib.Side
import com.github.bhlangonijr.chesslib.Square
import com.github.bhlangonijr.chesslib.move.Move

object Engine {

    private val values = mapOf(
        'p' to 100, 'n' to 320, 'b' to 330,
        'r' to 500, 'q' to 900, 'k' to 20000
    )

    fun bestMove(fen: String, depth: Int = 3): Move? {
        val board = Board()
        board.loadFromFen(fen)

        var best: Move? = null
        var bestScore = Int.MIN_VALUE

        for (move in board.legalMoves()) {
            board.doMove(move)
            val score = -search(board, depth - 1, Int.MIN_VALUE + 1, Int.MAX_VALUE)
            board.undoMove()

            if (score > bestScore) {
                bestScore = score
                best = move
            }
        }
        return best
    }

    private fun search(board: Board, depth: Int, alpha: Int, beta: Int): Int {
        if (depth == 0) return evaluate(board)
        if (board.isMated) return -99999 + depth
        if (board.isDraw) return 0

        var a = alpha
        for (move in board.legalMoves()) {
            board.doMove(move)
            val score = -search(board, depth - 1, -beta, -a)
            board.undoMove()

            if (score > a) a = score
            if (a >= beta) break
        }
        return a
    }

    private fun evaluate(board: Board): Int {
        var score = 0

        for (i in 0 until 64) {
            val piece = board.getPiece(Square.squareAt(i))
            if (piece == Piece.NONE) continue

            val value = values[piece.fenSymbol.lowercase().first()] ?: 0
            score += if (piece.pieceSide == Side.WHITE) value else -value
        }

        return if (board.sideToMove == Side.WHITE) score else -score
    }
}
