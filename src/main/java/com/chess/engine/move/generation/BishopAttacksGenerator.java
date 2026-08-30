package com.chess.engine.move.generation;

import static com.chess.engine.move.generation.Constants.ANTI_DIAGONALS;
import static com.chess.engine.move.generation.Constants.DIAGONALS;

import com.chess.engine.Utils;

public class BishopAttacksGenerator implements IAttacksGenerator {

    @Override
    public long generateAttacks(int square, long occupancyBitboard) {

        long bishopBitboard = 1L << square;

        int diag = Utils.getDiagonal(square);
        int antiDiag = Utils.getAntiDiagonal(square);
        
        long diagAttacks = getAttacks(bishopBitboard, occupancyBitboard, DIAGONALS[diag]);
        long antiDiagAttacks = getAttacks(bishopBitboard, occupancyBitboard, ANTI_DIAGONALS[antiDiag]);
        
        return diagAttacks | antiDiagAttacks;
    }

    private long getAttacks(long bishopBitboard, long occupancyBitboard, long MASK) {

        long o = occupancyBitboard & MASK;
        long b = bishopBitboard & MASK;

        long oDash = Long.reverseBytes(o);
        long bDash = Long.reverseBytes(b);

        long oMinus2B = o - 2*b;
        long oDashMinus2BDash = oDash - 2*bDash;
        return (oMinus2B ^ Long.reverseBytes(oDashMinus2BDash)) & MASK;
    }
}
