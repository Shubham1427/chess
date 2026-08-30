package com.chess.common;

public final class Constants {

    public static final int WHITE = 0;
    public static final int BLACK = 1;

    public static final int KING = 0;
    public static final int QUEEN = 1;
    public static final int BISHOP = 2;
    public static final int KNIGHT = 3;
    public static final int ROOK = 4;
    public static final int PAWN = 5;

    public static final int NUM_COLORS = 2;
    public static final int NUM_PIECE_TYPES = 6;

    public static final String[] PIECE_TYPE_TO_NAME = {
        "king",
        "queen",
        "bishop",
        "knight",
        "rook",
        "pawn"
    };
}
