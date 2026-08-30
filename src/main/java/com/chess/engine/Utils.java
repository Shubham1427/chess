package com.chess.engine;

public final class Utils {

    // Reverse bits within every single byte in a long (8-bit mirror)
    public static final long reverse8(long b) {
        b = ((b & 0xF0) >>> 4) | ((b & 0x0F) << 4);
        b = ((b & 0xCC) >>> 2) | ((b & 0x33) << 2);
        b = ((b & 0xAA) >>> 1) | ((b & 0x55) << 1);
        return b;
    }

    public static final int reverse8(int b) {
        b = ((b & 0xF0) >>> 4) | ((b & 0x0F) << 4);
        b = ((b & 0xCC) >>> 2) | ((b & 0x33) << 2);
        b = ((b & 0xAA) >>> 1) | ((b & 0x55) << 1);
        return b & 0xFF;
    }

    /**
     *  \f  0  1  2  3  4  5  6  7
        r_________________________
        7 | 7  6  5  4  3  2  1  0
        6 | 6  5  4  3  2  1  0 15
        5 | 5  4  3  2  1  0 15 14
        4 | 4  3  2  1  0 15 14 13
        3 | 3  2  1  0 15 14 13 12
        2 | 2  1  0 15 14 13 12 11
        1 | 1  0 15 14 13 12 11 10
        0 | 0 15 14 13 12 11 10  9

        Note that there is no 8th indexed diagonal
    */
    public static final int getDiagonal(int square) {
        int rank = getRank(square);
        int file = getFile(square);
        return (rank - file) & 15;
    }

    /**
     *  \f  0  1  2  3  4  5  6  7
        r_________________________
        7 | 0 15 14 13 12 11 10  9
        6 | 1  0 15 14 13 12 11 10
        5 | 2  1  0 15 14 13 12 11
        4 | 3  2  1  0 15 14 13 12
        3 | 4  3  2  1  0 15 14 13
        2 | 5  4  3  2  1  0 15 14
        1 | 6  5  4  3  2  1  0 15
        0 | 7  6  5  4  3  2  1  0

        Note that there is no 8th indexed anti-diagonal
    */
    public static final int getAntiDiagonal(int square) {
        int rank = getRank(square);
        int file = getFile(square);
        return (rank + file) ^ 7;
    }

    public static final int getRank(int square) {
        return square / 8;
    }

    public static final int getFile(int square) {
        return square % 8;
    }

    public static final int getSquare(int rank, int file) {
        return rank * 8 + file;
    }

    public static int getOpponentColor(int color) {
        return 1 - color;
    }
}
