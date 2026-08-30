package com.chess.common;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@AllArgsConstructor
public class BoardState {
    private List<PieceInfo> pieceInfos;
    private boolean whiteToMove;
    @Setter
    private String castlingRights;
    @Setter
    private int enPassantTarget;

    public void changeTurn() {
        whiteToMove = !whiteToMove;
    }
}
