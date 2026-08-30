package com.chess.engine.move.generation;

import java.util.List;

import static com.chess.common.Constants.WHITE;
import static com.chess.common.Constants.BLACK;
import static com.chess.common.Constants.NUM_COLORS;
import static com.chess.common.Constants.NUM_PIECE_TYPES;
import static com.chess.common.Constants.ROOK;

import com.chess.common.Coordinate;
import com.chess.common.PieceInfo;
import com.chess.engine.Board;
import com.chess.engine.Utils;

import lombok.Getter;

@Getter
public class BitboardsHandler {

    private long occupancyBitboard;
    private final long[] occupancyBitboardsByColor;

    private final long[][] pieceBitboards;

    private final int[] squareToPieceType;

    // between[sq1][sq2] = bitboard of all squares strictly between sq1 and sq2
    private final long[][] betweenBitboards;

    public BitboardsHandler(List<PieceInfo> pieceInfos) {
        pieceBitboards = new long[NUM_COLORS][NUM_PIECE_TYPES];
        occupancyBitboardsByColor = new long[NUM_COLORS];
        squareToPieceType = new int[64];
        betweenBitboards = new long[64][64];
        occupancyBitboard = 0L;

        for (int i = 0; i < 64; i++) {
            squareToPieceType[i] = -1;
        }

        pieceInfos.forEach(pieceInfo -> {
            Coordinate coordinate = pieceInfo.getCoordinate();
            long bitPosition = 1L << coordinate.toIndex();
            occupancyBitboard |= bitPosition;
            occupancyBitboardsByColor[pieceInfo.getColor()] |= bitPosition;
            pieceBitboards[pieceInfo.getColor()][pieceInfo.getType()] |= bitPosition;
            squareToPieceType[coordinate.toIndex()] = pieceInfo.getType();
        });

        for (int sq1 = 0; sq1 < 64; sq1++) {
            for (int sq2 = 0; sq2 < 64; sq2++) {
                betweenBitboards[sq1][sq2] = computeBetween(sq1, sq2);
            }
        }
    }

    public void movePieceOnBitboard(int color, int pieceType, long fromBit, long toBit) {
        pieceBitboards[color][pieceType] &= ~fromBit;
        pieceBitboards[color][pieceType] |= toBit;
        squareToPieceType[Long.numberOfTrailingZeros(fromBit)] = -1;
        squareToPieceType[Long.numberOfTrailingZeros(toBit)] = pieceType;
        occupancyBitboardsByColor[color] &= ~fromBit;
        occupancyBitboardsByColor[color] |= toBit;
        occupancyBitboard &= ~fromBit;
        occupancyBitboard |= toBit;
    }

    public void capturePieceOnBitboard(int color, int pieceType, long position) {
        pieceBitboards[color][pieceType] &= ~position;
        occupancyBitboardsByColor[color] &= ~position;
        occupancyBitboard &= ~position;
        squareToPieceType[Long.numberOfTrailingZeros(position)] = -1;
    }

    public long getSquaresBetween(int sq1, int sq2) {
        return betweenBitboards[sq1][sq2];
    }

    private long computeBetween(int sq1, int sq2) {
        int f1 = Utils.getFile(sq1);
        int f2 = Utils.getFile(sq2);
        int r1 = Utils.getRank(sq1);
        int r2 = Utils.getRank(sq2);

        int df = f2-f1;
        int dr = r2-r1;

        // Not aligned along rank, file, or diagonal -> no between squares
        if (!((df == 0) ^ (dr == 0) || Math.abs(df) == Math.abs(dr))) {
            return 0L;
        }

        long bb = 0L;
        int sf = (int)Math.signum(df);
        int sr = (int)Math.signum(dr);
        int f = f1 + sf;
        int r = r1 + sr;
        while (f != f2 || r != r2) {
            bb |= 1L << Utils.getSquare(r, f);
            f += sf;
            r += sr;
        }
        // Remove endpoints
        bb &= ~(1L << sq1);
        bb &= ~(1L << sq2);
        return bb;
    }

    public void printAllBitboards(Board board) {
        System.out.println("All Pieces Bitboard:");
        printBitboard(occupancyBitboard);

        System.out.println("White Rooks Bitboards");
        printBitboard(pieceBitboards[WHITE][ROOK]);

        System.out.println("Black Rooks Bitboards");
        printBitboard(pieceBitboards[BLACK][ROOK]);
    }

    private void printBitboard(long bitboard) {
        for (int row = 7; row >= 0; row--) {
            for (int col = 0; col < 8; col++) {
                Coordinate coordinate = new Coordinate(row, col);
                System.out.print(((bitboard & (1L << coordinate.toIndex())) != 0 ? "1 " : ". "));
            }
            System.out.println();
        }
    }
}
