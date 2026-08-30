package com.chess.engine.move.generation;

public interface IAttacksGenerator {

    public default long generateAttacks(int square) {
        throw new UnsupportedOperationException();
        // return generateAttacks(square, 0L);
    }

    public default long generateAttacks(int square, long occupancyBitboard) {
        throw new UnsupportedOperationException();
        // return generateAttacks(square);
    }

    // Only pawn attacks generator depends on color
    default long generateAttacks(int square, int color) {
        throw new UnsupportedOperationException();
    }
}
