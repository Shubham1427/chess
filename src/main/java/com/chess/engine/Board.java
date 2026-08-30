package com.chess.engine;

import static com.chess.common.Constants.BLACK;
import static com.chess.common.Constants.KING;
import static com.chess.common.Constants.PAWN;
import static com.chess.common.Constants.PIECE_TYPE_TO_NAME;
import static com.chess.common.Constants.ROOK;
import static com.chess.common.Constants.WHITE;

import com.chess.common.BoardState;
import com.chess.common.Coordinate;
import com.chess.common.MoveList;
import com.chess.common.MoveUtils;
import com.chess.engine.move.generation.BitboardsHandler;
import com.chess.engine.move.generation.LegalMovesGenerator;

import lombok.Getter;

@Getter
public class Board {

    private final BoardState boardState;
    private final BitboardsHandler bitboardsHandler;

    public Board(BoardState boardState, BitboardsHandler bitboardsHandler) {
        this.boardState = boardState;
        this.bitboardsHandler = bitboardsHandler;
    }

    public boolean isWhiteToMove() {
        return boardState.isWhiteToMove();
    }

    public String getCastlingRights() {
        return boardState.getCastlingRights();
    }

    public int getEnPassantTarget() {
        return boardState.getEnPassantTarget();
    }

    public void makeMove(int move) {
        int fromIndex = MoveUtils.decodeFrom(move);
        int toIndex = MoveUtils.decodeTo(move);
        int pieceType = MoveUtils.decodePiece(move);
        int flag = MoveUtils.decodeFlag(move);

        long fromBit = 1L << fromIndex;
        long toBit = 1L << toIndex;

        int color = boardState.isWhiteToMove() ? WHITE : BLACK;
        int opponentColor = Utils.getOpponentColor(color);

        // Check if the move is a capture and update the opponent's bitboards
        if (MoveUtils.isCaptureFlag(flag)) {
            int capturedPieceType = MoveUtils.getPieceTypeFromCaptureFlag(flag);
            bitboardsHandler.capturePieceOnBitboard(opponentColor, capturedPieceType, toBit);
        }

        // Capture the opponent's relevant pawn if en-passant move
        if (MoveUtils.isEnPassantFlag(flag)) {
            int capturedPawnSquare = flag == MoveUtils.MOVE_FLAG_EN_PASSANT_WHITE ? getEnPassantTarget() - 8
                    : getEnPassantTarget() + 8;
            System.out.println(capturedPawnSquare);
            bitboardsHandler.capturePieceOnBitboard(opponentColor, PAWN, 1L << capturedPawnSquare);
        }

        // Move the piece from fromBit to toBit
        bitboardsHandler.movePieceOnBitboard(color, pieceType, fromBit, toBit);

        // If move was a double pawn move, set the flag
        if (flag == MoveUtils.MOVE_FLAG_PAWN_DOUBLE) {
            int enPassantTarget = color == WHITE ? toIndex - 8 : toIndex + 8;
            boardState.setEnPassantTarget(enPassantTarget);
        } else
            boardState.setEnPassantTarget(-1);

        // If the move was a castling move, move the rook as well
        if (MoveUtils.isCastlingFlag(flag)) {
            int rookFromIndex;
            int rookToIndex;

            if (flag == MoveUtils.MOVE_FLAG_CASTLE_KS) {
                // Kingside castling
                rookFromIndex = toIndex + 1;
                rookToIndex = toIndex - 1;
            } else {
                // Queenside castling
                rookFromIndex = toIndex - 2;
                rookToIndex = toIndex + 1;
            }

            long rookFromBit = 1L << rookFromIndex;
            long rookToBit = 1L << rookToIndex;
            bitboardsHandler.movePieceOnBitboard(color, ROOK, rookFromBit, rookToBit);
        }

        if (pieceType == KING) {
            // Remove castling rights for that color
            if (color == WHITE) {
                boardState.setCastlingRights(
                    boardState.getCastlingRights().replace("K", "").replace("Q", ""));
            } else {
                boardState.setCastlingRights(
                    boardState.getCastlingRights().replace("k", "").replace("q", ""));
            }
        }
        if (pieceType == ROOK) {
            // Remove castling rights if a rook moves from its original square
            if (fromIndex == 0) // a1
                boardState.setCastlingRights(boardState.getCastlingRights().replace("Q", ""));
            else if (fromIndex == 7) // h1
                boardState.setCastlingRights(boardState.getCastlingRights().replace("K", ""));
            else if (fromIndex == 56) // a8
                boardState.setCastlingRights(boardState.getCastlingRights().replace("q", ""));
            else if (fromIndex == 63) // h8
                boardState.setCastlingRights(boardState.getCastlingRights().replace("k", ""));
        }

        boardState.changeTurn();
    }

    public static void main(String[] args) {
        String fen = "r1bq1rk1/pp2bppp/2n1pn2/2pp4/3P4/2P1PN2/PP1NBPPP/R1BQ1RK1 b - - 0 10";
        BoardState boardState = FENDecoder.decode(fen);
        BitboardsHandler bitboardsHandler = new BitboardsHandler(boardState.getPieceInfos());
        Board board = new Board(boardState, bitboardsHandler);
        LegalMovesGenerator legalMoveGenerator = new LegalMovesGenerator(bitboardsHandler);
        MoveList legalMoves = legalMoveGenerator.generateLegalMoves(boardState.isWhiteToMove(),
                boardState.getCastlingRights(),
                boardState.getEnPassantTarget());
        printMoveBoard(legalMoves);
        bitboardsHandler.printAllBitboards(board);
    }

    // Some Debug methods to visualize the moves
    // and the bitboards

    private static void printMoveBoard(MoveList legalMoves) {
        char[][] board = new char[8][8];

        // Fill board with dots
        for (int rank = 0; rank < 8; rank++) {
            for (int file = 0; file < 8; file++) {
                board[rank][file] = '.';
            }
        }

        for (int i = 0; i < legalMoves.getCount(); i++) {
            int move = legalMoves.getMoves()[i];

            int from = MoveUtils.decodeFrom(move);
            int to = MoveUtils.decodeTo(move);
            int pieceType = MoveUtils.decodePiece(move);

            Coordinate fromCoord = new Coordinate(from);
            Coordinate toCoord = new Coordinate(to);
            board[toCoord.getRow()][toCoord.getColumn()] = '*';

            board[fromCoord.getRow()][fromCoord.getColumn()] = PIECE_TYPE_TO_NAME[pieceType].charAt(0);
        }

        // Print board from top to bottom
        for (int rank = 7; rank >= 0; rank--) {
            System.out.print((rank + 1) + " ");
            for (int file = 0; file < 8; file++) {
                System.out.print(board[rank][file] + " ");
            }
            System.out.println();
        }

        System.out.println("  a b c d e f g h");
    }
}
