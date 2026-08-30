package com.chess.engine.move.generation;

import static com.chess.common.Constants.WHITE;
import static com.chess.engine.move.generation.Constants.NOT_FILES;
import static com.chess.engine.move.generation.Constants.NOT_RANKS;
import static com.chess.engine.move.generation.Constants.RANKS;

public class PawnMovesGenerator implements IAttacksGenerator {

    @Override
    public long generateAttacks(int square, int color) {
        long pawn = 1L << square;
        if (color == WHITE) {
            long left = (pawn & NOT_FILES[0]) << 7;
            long right = (pawn & NOT_FILES[7]) << 9;
            return left | right;
        } else {
            long left = (pawn & NOT_FILES[0]) >>> 9;
            long right = (pawn & NOT_FILES[7]) >>> 7;
            return left | right;
        }
    }

    public long generateNonAttackingMoves(int square, int color, long occupancyBitboard) {
        long pawnBitboard = 1L << square;
        long moves = 0L;

        if (color == WHITE) {
            moves = ((pawnBitboard & NOT_RANKS[7]) << 8) & ~occupancyBitboard;
            if (moves > 0L)
                moves |= (pawnBitboard & RANKS[1]) << 16;
        } else {
            moves = ((pawnBitboard & NOT_RANKS[0]) >>> 8) & ~occupancyBitboard;
            if (moves > 0L)
                moves |= (pawnBitboard & RANKS[6]) >>> 16;
        }

        return moves & ~occupancyBitboard;
    }
}
