package com.chess.engine.move.generation;

import static com.chess.engine.move.generation.Constants.FILES;

import com.chess.engine.Utils;

public class RookAttacksGenerator implements IAttacksGenerator {

    @Override
    public long generateAttacks(int square, long occupancyBitboard) {

        long rookBitboard = 1L << square;

        int rank = Utils.getRank(square);
        int file = Utils.getFile(square);
        
        long rankAttacks = getRankAttacks(rookBitboard, occupancyBitboard, rank);
        long fileAttacks = getFileAttacks(rookBitboard, occupancyBitboard, file);
        
        return rankAttacks | fileAttacks;
    }

    private long getRankAttacks(long rookBitboard, long occupancyBitboard, int rank) {
        int shiftAmount = rank * 8;
        int o = (int)((occupancyBitboard >>> shiftAmount) & 0xFF);
        int r = (int)((rookBitboard >>> shiftAmount) & 0xFF);

        // Horizontal mirroring
        int oDash = Utils.reverse8(o);
        int rDash = Utils.reverse8(r);

        int oMinus2R = (o-2*r) & 0xFF;
        int oDashMinus2RDash = (oDash - 2*rDash) & 0xFF;
        int rankAttacks = oMinus2R ^ Utils.reverse8(oDashMinus2RDash);

        return (long)(rankAttacks) << shiftAmount;
    }

    private long getFileAttacks(long rookBitboard, long occupancyBitboard, int file) {

        long FILE_MASK = FILES[file];

        long o = occupancyBitboard & FILE_MASK;
        long r = rookBitboard & FILE_MASK;

        // Vertical mirroring
        long oDash = Long.reverseBytes(o);
        long rDash = Long.reverseBytes(r);

        long oMinus2R = o - 2*r;
        long oDashMinus2RDash = oDash - 2*rDash;
        return (oMinus2R ^ Long.reverseBytes(oDashMinus2RDash)) & FILE_MASK;
    }

}
