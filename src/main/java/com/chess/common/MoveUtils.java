package com.chess.common;

public class MoveUtils {

    /**
     * Encodes a move into a single integer.
     * The encoding format is:
     * - First 6 bits: 'from' square (0-63)
     * - Next 6 bits: 'to' square (0-63)
     * - Next 3 bits: 'piece' (0-5, representing piece types)
     * - Next 5 bits: 'flag' (0-8)
     */

    public static final int MOVE_FLAG_NORMAL = 0;
    public static final int MOVE_FLAG_CAPTURE_Q = 1;
    public static final int MOVE_FLAG_CAPTURE_B = 2;
    public static final int MOVE_FLAG_CAPTURE_N = 3;
    public static final int MOVE_FLAG_CAPTURE_R = 4;
    public static final int MOVE_FLAG_CAPTURE_P = 5;
    public static final int MOVE_FLAG_EN_PASSANT_WHITE = 6;
    public static final int MOVE_FLAG_EN_PASSANT_BLACK = 7;
    public static final int MOVE_FLAG_PAWN_DOUBLE = 8;
    public static final int MOVE_FLAG_CASTLE_KS = 9;
    public static final int MOVE_FLAG_CASTLE_QS = 10;

    public static int encodeMove(int from, int to, int pieceType, int flag) {
        // Encoding logic: combine from and to squares and piece information into a single integer
        return (from) | (to << 6) | (pieceType << 12) | (flag << 15);
    }

    public static int decodeFrom(int move) {
        // Extract the 'from' square from the encoded move
        return move & 0x3F; // 0x3F is 63 in decimal, which masks the first 6 bits
    }

    public static int decodeTo(int move) {
        // Extract the 'to' square from the encoded move
        return (move >> 6) & 0x3F; // Shift right by 6 bits and mask
    }

    public static int decodePiece(int move) {
        // Extract the 'piece' from the encoded move
        return (move >> 12) & 0x07; // Shift right by 12 bits and mask
    }

    public static int decodeFlag(int move) {
        // Extract the 'flag' from the encoded move
        return (move >> 15) & 0x1F; // Shift right by 15 bits and mask
    }

    public static int getPieceTypeFromCaptureFlag(int flag) {
        return flag - MoveUtils.MOVE_FLAG_CAPTURE_Q + 1;
    }

    public static int getCaptureFlagFromPieceType(int pieceType) {
        return MoveUtils.MOVE_FLAG_CAPTURE_Q + pieceType - 1;
    }

    public static boolean isCaptureFlag(int flag) {
        return flag >= MOVE_FLAG_CAPTURE_Q && flag <= MOVE_FLAG_CAPTURE_P;
    }

    public static boolean isEnPassantFlag(int flag) {
        return flag == MOVE_FLAG_EN_PASSANT_WHITE || flag == MOVE_FLAG_EN_PASSANT_BLACK;
    }

    public static boolean isCastlingFlag(int flag) {
        return flag == MOVE_FLAG_CASTLE_KS || flag == MOVE_FLAG_CASTLE_QS;
    }
}
