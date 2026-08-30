package com.chess;

import java.io.IOException;
import javax.swing.SwingUtilities;

import com.chess.common.BoardState;
import com.chess.engine.ChessEngine;
import com.chess.engine.FENDecoder;
import com.chess.ui.MainFrame;

public class ChessApplication {
    public static void main(String[] args) {
        String fen = "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1";
        BoardState boardState = FENDecoder.decode(fen);
        new ChessEngine(boardState);
        SwingUtilities.invokeLater(() -> {
            try {
                System.out.println("Starting Chess Application with FEN: " + fen);
                new MainFrame(boardState);
            } catch (IOException e) {
                e.printStackTrace();
            }
        });
    }
}
