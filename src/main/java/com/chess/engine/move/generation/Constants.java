package com.chess.engine.move.generation;

import com.chess.engine.Utils;

public final class Constants {

    public static final String BENCHMARKING_FEN = "r1bq1rk1/pp2bppp/2n1pn2/2pp4/3P4/2P1PN2/PP1NBPPP/R1BQ1RK1 b - - 0 10";

    public static final long[] RANKS = new long[8];
    public static final long[] NOT_RANKS = new long[8];

    public static final long[] FILES = new long[8];
    public static final long[] NOT_FILES = new long[8];
    
    public static final long NOT_FILE_AB;
    public static final long NOT_FILE_GH;
    public static final long NOT_RANK_12;
    public static final long NOT_RANK_78;
    
    public static final long[] DIAGONALS = new long[16];
    public static final long[] ANTI_DIAGONALS = new long[16];

    static {
        for (int sq = 0; sq < 64; sq++) {
            int rank = Utils.getRank(sq);
            int file = Utils.getFile(sq);
            int diag = Utils.getDiagonal(sq);
            int antiDiag = Utils.getAntiDiagonal(sq);
            long bb = 1L << sq;
            RANKS[rank] |= bb;
            FILES[file] |= bb;
            DIAGONALS[diag] |= bb;
            ANTI_DIAGONALS[antiDiag] |= bb;
        }

        for (int i=0; i<8; i++) {
            NOT_RANKS[i] = ~RANKS[i];
            NOT_FILES[i] = ~FILES[i];
        }

        NOT_FILE_AB = NOT_FILES[0] & NOT_FILES[1];
        NOT_FILE_GH = NOT_FILES[6] & NOT_FILES[7];
        NOT_RANK_12 = NOT_RANKS[0] & NOT_RANKS[1];
        NOT_RANK_78 = NOT_RANKS[6] & NOT_RANKS[7];
    }
}
