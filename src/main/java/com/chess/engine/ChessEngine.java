package com.chess.engine;

import com.chess.common.BoardState;
import com.chess.common.MoveList;
import com.chess.engine.move.generation.BitboardsHandler;
import com.chess.engine.move.generation.LegalMovesGenerator;

public class ChessEngine {
    private static ChessEngine INSTANCE;
    private BitboardsHandler bitboardsHandler;
    private Board board;
    private LegalMovesGenerator legalMoveGenerator;

    public ChessEngine(BoardState boardState) {
        bitboardsHandler = new BitboardsHandler(boardState.getPieceInfos());
        this.board = new Board(boardState, bitboardsHandler);
        this.legalMoveGenerator = new LegalMovesGenerator(bitboardsHandler);
        ChessEngine.INSTANCE = this;
    }

    public static ChessEngine getInstance() {
        return INSTANCE;
    }

    public MoveList generateLegalMoves() {
        return legalMoveGenerator.generateLegalMoves(board.isWhiteToMove(), board.getCastlingRights(), board.getEnPassantTarget());
    }

    public MoveList getLastGeneratedLegalMoves() {
        return legalMoveGenerator.getMoveList();
    }

    public void makeMove(int move) {
        board.makeMove(move);
    }
}
