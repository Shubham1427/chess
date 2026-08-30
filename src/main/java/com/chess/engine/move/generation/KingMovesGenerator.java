package com.chess.engine.move.generation;

import static com.chess.common.Constants.BLACK;
import static com.chess.engine.move.generation.Constants.*;

public class KingMovesGenerator implements IAttacksGenerator {

    @Override
    public long generateAttacks(int square) {

        long kingBitboard = 1l << square;
        long attacks = 0L;

        // King attack patterns
        long m1 = (kingBitboard & NOT_FILES[0]) >>> 1;
        long m2 = (kingBitboard & NOT_FILES[0] & NOT_RANKS[7]) << 7;
        long m3 = (kingBitboard & NOT_RANKS[7]) << 8;
        long m4 = (kingBitboard & NOT_FILES[7] & NOT_RANKS[7]) << 9;
        long m5 = (kingBitboard & NOT_FILES[7]) << 1;
        long m7 = (kingBitboard & NOT_FILES[7] & NOT_RANKS[0]) >>> 7;
        long m8 = (kingBitboard & NOT_RANKS[0]) >>> 8;
        long m9 = (kingBitboard & NOT_FILES[0] & NOT_RANKS[0]) >>> 9;

        attacks |= m1 | m2 | m3 | m4 | m5 | m7 | m8 | m9;

        return attacks;
    }

    public long generateCastlingMoves (int square, long rooksBitboard, long occupancyBitboard, String castlingRights, int color) {
        long castlingMoves = 0L;

        int kingSquare = 4, kRookSquare = 7, qRookSquare = 0;
        boolean canCastleKSide = castlingRights.contains("K");
        boolean canCastleQSide = castlingRights.contains("Q");

        if (color == BLACK) {
            kingSquare += 56;
            kRookSquare += 56;
            qRookSquare += 56;
            canCastleKSide = castlingRights.contains("k");
            canCastleQSide = castlingRights.contains("q");
        }

        if (square != kingSquare)
            return castlingMoves;

        if (canCastleKSide) {
            boolean kRookPresent = (rooksBitboard & (1L << kRookSquare)) != 0;
            boolean allSquaresEmpty = ((3L << (kingSquare+1)) & occupancyBitboard) == 0;
            if (kRookPresent && allSquaresEmpty)
                castlingMoves |= 1L << (kingSquare + 2);
        }

        if (canCastleQSide) {
            boolean qRookPresent = (rooksBitboard & (1L << qRookSquare)) != 0;
            boolean allSquaresEmpty = ((7L << (qRookSquare+1)) & occupancyBitboard) == 0;
            if (qRookPresent && allSquaresEmpty)
                castlingMoves |= 1L << (kingSquare - 2);
        }

        return castlingMoves;
    }
}
