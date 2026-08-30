package com.chess.engine.move.generation;

import static com.chess.engine.move.generation.Constants.*;

public final class KnightAttacksGenerator implements IAttacksGenerator {

    private static final long MASK_M1 = NOT_FILE_GH & NOT_RANKS[7];
    private static final long MASK_M2 = NOT_FILES[7] & NOT_RANK_78;
    private static final long MASK_M3 = NOT_FILES[0] & NOT_RANK_78;
    private static final long MASK_M4 = NOT_FILE_AB & NOT_RANKS[7];
    private static final long MASK_M5 = NOT_FILE_AB & NOT_RANKS[0];
    private static final long MASK_M6 = NOT_FILES[0] & NOT_RANK_12;
    private static final long MASK_M7 = NOT_FILES[7] & NOT_RANK_12;
    private static final long MASK_M8 = NOT_FILE_GH & NOT_RANKS[0];

    private final static long[] knightTable = new long[64];

    static {
        long bb = 1;
        for (int i = 0; i < 64; i++) {
            knightTable[i] = calculateAttacks(bb);
            bb = bb << 1;
        }
    }

    @Override
    public long generateAttacks(int square) {
        return knightTable[square];
    }

    private static long calculateAttacks(long knightBitboard) {
        long attacks = 0L;

        // Knight attack patterns
        long m1 = (knightBitboard & MASK_M1) << 10;
        long m2 = (knightBitboard & MASK_M2) << 17;
        long m3 = (knightBitboard & MASK_M3) << 15;
        long m4 = (knightBitboard & MASK_M4) << 6;
        long m5 = (knightBitboard & MASK_M5) >>> 10;
        long m6 = (knightBitboard & MASK_M6) >>> 17;
        long m7 = (knightBitboard & MASK_M7) >>> 15;
        long m8 = (knightBitboard & MASK_M8) >>> 6;

        attacks |= m1 | m2 | m3 | m4 | m5 | m6 | m7 | m8;
        return attacks;
    }

}
